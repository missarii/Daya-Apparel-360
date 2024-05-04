package com.daya.erp.purchasing;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import com.daya.erp.inventory.Item;
import com.daya.erp.inventory.ItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class PurchasingController {

    private final SupplierRepository supplierRepo;
    private final PurchaseRequisitionRepository reqRepo;
    private final PurchaseOrderRepository poRepo;
    private final ItemRepository itemRepo;
    private final AuditService auditService;

    public PurchasingController(SupplierRepository supplierRepo, PurchaseRequisitionRepository reqRepo,
                                PurchaseOrderRepository poRepo, ItemRepository itemRepo, AuditService auditService) {
        this.supplierRepo = supplierRepo;
        this.reqRepo = reqRepo;
        this.poRepo = poRepo;
        this.itemRepo = itemRepo;
        this.auditService = auditService;
    }

    @GetMapping("/suppliers")
    public ApiResponse<List<Supplier>> listSuppliers() {
        return ApiResponse.ok(supplierRepo.findAll());
    }

    public static class CreateSupplierRequest {
        @javax.validation.constraints.NotBlank public String supplierCode;
        @javax.validation.constraints.NotBlank public String supplierName;
        public String country = "Sri Lanka";
        public Integer leadTimeDays = 10;
    }

    @PostMapping("/suppliers")
    @PreAuthorize("hasAnyAuthority('PROCUREMENT_OFFICER','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Supplier> createSupplier(@Valid @RequestBody CreateSupplierRequest req) {
        Supplier saved = supplierRepo.save(new Supplier(req.supplierCode, req.supplierName, req.country, req.leadTimeDays));
        auditService.logAction("CREATE_SUPPLIER", "SUPPLIER", saved.getId(), "Onboarded supplier " + saved.getSupplierName());
        return ApiResponse.ok("Supplier onboarded", saved);
    }

    @GetMapping("/purchase-requisitions")
    public ApiResponse<List<PurchaseRequisition>> listRequisitions() {
        return ApiResponse.ok(reqRepo.findAllByOrderByIdDesc());
    }

    @GetMapping("/purchase-orders")
    public ApiResponse<List<PurchaseOrder>> listPOs() {
        return ApiResponse.ok(poRepo.findAllByOrderByIdDesc());
    }

    public static class ConvertPrRequest {
        public Long supplierId = 1L;
        public BigDecimal unitPrice;
    }

    @PostMapping("/purchase-requisitions/{id}/convert-to-po")
    @PreAuthorize("hasAnyAuthority('PROCUREMENT_OFFICER','ERP_ADMIN')")
    @Transactional
    public ApiResponse<PurchaseOrder> convertPrToPo(@PathVariable Long id, @RequestBody(required = false) ConvertPrRequest req) {
        PurchaseRequisition pr = reqRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Requisition not found"));
        if (!"OPEN".equals(pr.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_PR_STATE", "Requisition already converted");
        }
        Supplier sup = supplierRepo.findById(req != null && req.supplierId != null ? req.supplierId : 1L)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Supplier not found"));
        Item item = itemRepo.findById(pr.getItemId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Item not found"));

        BigDecimal unitPrice = (req != null && req.unitPrice != null) ? req.unitPrice : item.getStandardCost();
        PurchaseOrder po = new PurchaseOrder();
        po.setPoNumber(String.format("PO-2024-%04d", poRepo.count() + 1));
        po.setSupplierId(sup.getId());
        po.setRequisitionId(pr.getId());
        po.setItemId(item.getId());
        po.setOrderedQty(pr.getShortageQty());
        po.setUnitPrice(unitPrice);
        po.setTotalAmount(pr.getShortageQty().multiply(unitPrice).setScale(2, RoundingMode.HALF_UP));
        po.setExpectedDeliveryDate(LocalDate.now().plusDays(sup.getLeadTimeDays()));
        po.setStatus("PENDING_APPROVAL");

        PurchaseOrder saved = poRepo.save(po);
        pr.setStatus("CONVERTED");
        reqRepo.save(pr);
        auditService.logStatus("PURCHASE_ORDER", saved.getId(), "NEW", "PENDING_APPROVAL", "Converted from " + pr.getReqNumber());
        return ApiResponse.ok("Purchase Order created from requisition", saved);
    }

    public static class CreatePoRequest {
        @NotNull public Long supplierId;
        @NotNull public Long itemId;
        @NotNull @Positive public BigDecimal orderedQty;
        @NotNull @Positive public BigDecimal unitPrice;
    }

    @PostMapping("/purchase-orders")
    @PreAuthorize("hasAnyAuthority('PROCUREMENT_OFFICER','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PurchaseOrder> createPo(@Valid @RequestBody CreatePoRequest req) {
        PurchaseOrder po = new PurchaseOrder();
        po.setPoNumber(String.format("PO-2024-%04d", poRepo.count() + 1));
        po.setSupplierId(req.supplierId);
        po.setItemId(req.itemId);
        po.setOrderedQty(req.orderedQty);
        po.setUnitPrice(req.unitPrice);
        po.setTotalAmount(req.orderedQty.multiply(req.unitPrice).setScale(2, RoundingMode.HALF_UP));
        po.setExpectedDeliveryDate(LocalDate.now().plusDays(10));
        po.setStatus("PENDING_APPROVAL");
        PurchaseOrder saved = poRepo.save(po);
        auditService.logStatus("PURCHASE_ORDER", saved.getId(), "NEW", "PENDING_APPROVAL", "Direct PO created");
        return ApiResponse.ok("Purchase order created", saved);
    }

    @PostMapping("/purchase-orders/{id}/approve")
    @PreAuthorize("hasAnyAuthority('PROCUREMENT_OFFICER','ERP_ADMIN')")
    public ApiResponse<PurchaseOrder> approvePo(@PathVariable Long id) {
        PurchaseOrder po = poRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Purchase order not found"));
        if (!"DRAFT".equals(po.getStatus()) && !"PENDING_APPROVAL".equals(po.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_PO_STATE", "PO cannot be approved in status " + po.getStatus());
        }
        String old = po.getStatus();
        po.setStatus("APPROVED");
        poRepo.save(po);
        auditService.logStatus("PURCHASE_ORDER", po.getId(), old, "APPROVED", "PO approved for supplier dispatch");
        return ApiResponse.ok("Purchase order approved", po);
    }
}
// purchasing update on 2023-05-12
// purchasing update on 2023-05-29
// purchasing update on 2023-07-03
// purchasing update on 2023-08-04
// purchasing update on 2023-08-31
// purchasing update on 2024-01-23
// purchasing update on 2024-02-19
// purchasing update on 2024-08-15
// purchasing update on 2023-08-18
// purchasing update on 2023-12-13
// purchasing update on 2024-03-14
// purchasing update on 2024-04-30
// purchasing update on 2024-05-04
