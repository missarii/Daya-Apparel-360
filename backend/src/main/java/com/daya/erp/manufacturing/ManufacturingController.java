package com.daya.erp.manufacturing;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import com.daya.erp.inventory.InventoryBalance;
import com.daya.erp.inventory.InventoryBalanceRepository;
import com.daya.erp.inventory.InventoryService;
import com.daya.erp.inventory.Item;
import com.daya.erp.inventory.ItemRepository;
import com.daya.erp.sales.SalesOrder;
import com.daya.erp.sales.SalesOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ManufacturingController {

    private final BomHeaderRepository bomRepo;
    private final RoutingStepRepository routingRepo;
    private final ProductionOrderRepository prodRepo;
    private final SalesOrderRepository salesOrderRepo;
    private final InventoryBalanceRepository balanceRepo;
    private final ItemRepository itemRepo;
    private final InventoryService inventoryService;
    private final AuditService auditService;

    public ManufacturingController(BomHeaderRepository bomRepo, RoutingStepRepository routingRepo,
                                   ProductionOrderRepository prodRepo, SalesOrderRepository salesOrderRepo,
                                   InventoryBalanceRepository balanceRepo, ItemRepository itemRepo,
                                   InventoryService inventoryService, AuditService auditService) {
        this.bomRepo = bomRepo;
        this.routingRepo = routingRepo;
        this.prodRepo = prodRepo;
        this.salesOrderRepo = salesOrderRepo;
        this.balanceRepo = balanceRepo;
        this.itemRepo = itemRepo;
        this.inventoryService = inventoryService;
        this.auditService = auditService;
    }

    @GetMapping("/boms")
    public ApiResponse<List<BomHeader>> listBoms() {
        return ApiResponse.ok(bomRepo.findAll());
    }

    @GetMapping("/routings")
    public ApiResponse<List<RoutingStep>> listRoutings() {
        return ApiResponse.ok(routingRepo.findAll());
    }

    @GetMapping("/production-orders")
    public ApiResponse<List<ProductionOrder>> listProductionOrders() {
        return ApiResponse.ok(prodRepo.findAllByOrderByIdDesc());
    }

    public static class CreateProdOrderRequest {
        @NotNull public Long salesOrderId;
        public String productionLine = "LINE-A1";
        @NotNull @Positive public Integer plannedQty;
        public LocalDate plannedStartDate = LocalDate.now();
        public LocalDate plannedEndDate = LocalDate.now().plusDays(14);
    }

    @PostMapping("/production-orders")
    @PreAuthorize("hasAnyAuthority('PRODUCTION_MANAGER','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ApiResponse<ProductionOrder> createProductionOrder(@Valid @RequestBody CreateProdOrderRequest req) {
        SalesOrder so = salesOrderRepo.findById(req.salesOrderId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Sales order not found"));
        if (!"CONFIRMED".equals(so.getStatus()) && !"IN_PRODUCTION".equals(so.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_ORDER_STATE", "Sales order must be CONFIRMED before creating production order");
        }
        Long styleId = so.getLines().isEmpty() ? 1L : so.getLines().get(0).getProductStyleId();
        ProductionOrder po = new ProductionOrder();
        po.setProdOrderNumber(String.format("PRO-2024-%04d", prodRepo.count() + 1));
        po.setSalesOrderId(so.getId());
        po.setProductStyleId(styleId);
        po.setProductionLine(req.productionLine);
        po.setPlannedQty(req.plannedQty);
        po.setPlannedStartDate(req.plannedStartDate);
        po.setPlannedEndDate(req.plannedEndDate);
        po.setStatus("PLANNED");

        List<RoutingStep> steps = routingRepo.findByProductStyleIdOrderBySequenceNoAsc(styleId);
        for (RoutingStep s : steps) {
            po.getOperations().add(new ProductionOperation(po, s.getSequenceNo(), s.getOperationCode(), s.getOperationName(), req.plannedQty));
        }

        ProductionOrder saved = prodRepo.save(po);
        auditService.logStatus("PRODUCTION_ORDER", saved.getId(), "NEW", "PLANNED", "Created " + saved.getProdOrderNumber());
        return ApiResponse.ok("Production order planned", saved);
    }

    public static class ReleaseRequest {
        public boolean overrideFlag = false;
        public String overrideReason = "";
    }

    @PostMapping("/production-orders/{id}/release")
    @PreAuthorize("hasAnyAuthority('PRODUCTION_MANAGER','ERP_ADMIN')")
    @Transactional
    public ApiResponse<ProductionOrder> releaseOrder(@PathVariable Long id, @RequestBody(required = false) ReleaseRequest req) {
        ProductionOrder po = prodRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Production order not found"));
        if (!"PLANNED".equals(po.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_PROD_STATE", "Only PLANNED production orders can be released");
        }
        boolean override = req != null && req.overrideFlag;

        BomHeader bom = bomRepo.findFirstByProductStyleIdAndActiveTrue(po.getProductStyleId()).orElse(null);
        if (bom != null && !override) {
            for (BomLine bl : bom.getLines()) {
                BigDecimal needed = bl.getQtyPerGarment().multiply(BigDecimal.valueOf(po.getPlannedQty()));
                InventoryBalance bal = balanceRepo.findByWarehouseIdAndItemId(1L, bl.getItemId()).orElse(null);
                BigDecimal onHand = bal != null ? bal.getOnHandQty() : BigDecimal.ZERO;
                if (onHand.compareTo(needed) < 0) {
                    String itemName = itemRepo.findById(bl.getItemId()).map(Item::getItemName).orElse("Item#" + bl.getItemId());
                    throw new BusinessException(HttpStatus.CONFLICT, "INSUFFICIENT_MATERIAL",
                            String.format("Insufficient material for %s: need %s, on-hand %s. Receive pending PO or apply authorized override.",
                                    itemName, needed, onHand));
                }
            }
        }

        // Issue materials when sufficient stock exists
        if (bom != null) {
            for (BomLine bl : bom.getLines()) {
                BigDecimal needed = bl.getQtyPerGarment().multiply(BigDecimal.valueOf(po.getPlannedQty()));
                InventoryBalance bal = balanceRepo.findByWarehouseIdAndItemId(1L, bl.getItemId()).orElse(null);
                if (bal != null && bal.getOnHandQty().compareTo(needed) >= 0) {
                    inventoryService.consumeOrIssueToProduction(po.getSalesOrderId(), 1L, bl.getItemId(), needed, po.getProdOrderNumber());
                }
            }
        }

        po.setStatus("RELEASED");
        po.setMaterialOverride(override);
        prodRepo.save(po);
        auditService.logStatus("PRODUCTION_ORDER", po.getId(), "PLANNED", "RELEASED",
                override ? "Authorized material override: " + req.overrideReason : "Materials verified & issued");

        salesOrderRepo.findById(po.getSalesOrderId()).ifPresent(so -> {
            if ("CONFIRMED".equals(so.getStatus())) {
                so.setStatus("IN_PRODUCTION");
                salesOrderRepo.save(so);
                auditService.logStatus("SALES_ORDER", so.getId(), "CONFIRMED", "IN_PRODUCTION", "Production released: " + po.getProdOrderNumber());
            }
        });

        return ApiResponse.ok("Production order released to floor", po);
    }

    public static class ProgressRequest {
        @NotNull @Positive public Integer completedQty;
        public Integer rejectedQty = 0;
    }

    @PostMapping("/production-orders/{id}/operations/{opId}/progress")
    @PreAuthorize("hasAnyAuthority('PRODUCTION_MANAGER','ERP_ADMIN')")
    @Transactional
    public ApiResponse<ProductionOrder> recordOperationProgress(@PathVariable Long id, @PathVariable Long opId,
                                                                @Valid @RequestBody ProgressRequest req) {
        ProductionOrder po = prodRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Production order not found"));
        if ("PLANNED".equals(po.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_PROD_STATE", "Release production order before recording WIP");
        }
        ProductionOperation target = po.getOperations().stream()
                .filter(op -> op.getId().equals(opId))
                .findFirst()
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Operation not found"));

        target.setCompletedQty(req.completedQty);
        target.setRejectedQty(req.rejectedQty != null ? req.rejectedQty : 0);
        target.setStatus(req.completedQty >= target.getPlannedQty() ? "COMPLETED" : "IN_PROGRESS");

        boolean allDone = po.getOperations().stream().allMatch(op -> "COMPLETED".equals(op.getStatus()));
        String oldStatus = po.getStatus();
        if (allDone) {
            po.setStatus("COMPLETED");
            po.setCompletedQty(target.getCompletedQty());
        } else {
            po.setStatus("IN_PROGRESS");
        }
        prodRepo.save(po);
        if (!oldStatus.equals(po.getStatus())) {
            auditService.logStatus("PRODUCTION_ORDER", po.getId(), oldStatus, po.getStatus(),
                    "Operation " + target.getOperationCode() + " updated (" + req.completedQty + " pcs)");
        }
        return ApiResponse.ok("Operation progress recorded", po);
    }
}
// manufacturing update on 2023-08-28
// manufacturing update on 2023-09-08
// manufacturing update on 2023-08-18
// manufacturing update on 2023-11-16
// manufacturing update on 2024-01-23
// manufacturing update on 2024-05-13
// manufacturing update on 2024-09-09
