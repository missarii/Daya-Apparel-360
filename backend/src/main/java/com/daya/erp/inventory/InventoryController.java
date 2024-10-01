package com.daya.erp.inventory;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import com.daya.erp.purchasing.PurchaseOrder;
import com.daya.erp.purchasing.PurchaseOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class InventoryController {

    private final ItemRepository itemRepo;
    private final WarehouseRepository warehouseRepo;
    private final InventoryBalanceRepository balanceRepo;
    private final StockMovementRepository movementRepo;
    private final MaterialBatchRepository batchRepo;
    private final StockReservationRepository reservationRepo;
    private final PurchaseOrderRepository poRepo;
    private final InventoryService inventoryService;
    private final AuditService auditService;

    public InventoryController(ItemRepository itemRepo, WarehouseRepository warehouseRepo,
                               InventoryBalanceRepository balanceRepo, StockMovementRepository movementRepo,
                               MaterialBatchRepository batchRepo, StockReservationRepository reservationRepo,
                               PurchaseOrderRepository poRepo, InventoryService inventoryService,
                               AuditService auditService) {
        this.itemRepo = itemRepo;
        this.warehouseRepo = warehouseRepo;
        this.balanceRepo = balanceRepo;
        this.movementRepo = movementRepo;
        this.batchRepo = batchRepo;
        this.reservationRepo = reservationRepo;
        this.poRepo = poRepo;
        this.inventoryService = inventoryService;
        this.auditService = auditService;
    }

    @GetMapping("/inventory/items")
    public ApiResponse<List<Item>> listItems() {
        return ApiResponse.ok(itemRepo.findAll());
    }

    @GetMapping("/inventory/warehouses")
    public ApiResponse<List<Warehouse>> listWarehouses() {
        return ApiResponse.ok(warehouseRepo.findAll());
    }

    @GetMapping("/inventory/balances")
    public ApiResponse<List<InventoryBalance>> listBalances() {
        return ApiResponse.ok(balanceRepo.findAll());
    }

    @GetMapping("/inventory/movements")
    public ApiResponse<List<StockMovement>> listMovements() {
        return ApiResponse.ok(movementRepo.findTop100ByOrderByCreatedAtDesc());
    }

    @GetMapping("/inventory/batches")
    public ApiResponse<List<MaterialBatch>> listBatches() {
        return ApiResponse.ok(batchRepo.findAllByOrderByIdDesc());
    }

    @GetMapping("/inventory/reservations")
    public ApiResponse<List<StockReservation>> listReservations() {
        return ApiResponse.ok(reservationRepo.findAll());
    }

    public static class GoodsReceiptRequest {
        @NotNull public Long purchaseOrderId;
        public Long warehouseId = 1L;
        @NotNull @Positive public BigDecimal receivedQty;
        public String notes = "Supplier delivery received";
    }

    @PostMapping("/goods-receipts")
    @PreAuthorize("hasAnyAuthority('WAREHOUSE_OFFICER','ERP_ADMIN')")
    @Transactional
    public ApiResponse<Map<String, Object>> postGoodsReceipt(@Valid @RequestBody GoodsReceiptRequest req) {
        PurchaseOrder po = poRepo.findById(req.purchaseOrderId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Purchase order not found"));
        if (!"APPROVED".equals(po.getStatus()) && !"PARTIALLY_RECEIVED".equals(po.getStatus())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_PO_STATE", "PO must be APPROVED before receiving materials");
        }
        InventoryBalance bal = inventoryService.postMovement(req.warehouseId, po.getItemId(), "GOODS_RECEIPT",
                req.receivedQty, po.getUnitPrice(), "PURCHASE_ORDER", po.getPoNumber(), req.notes);

        po.setReceivedQty(po.getReceivedQty().add(req.receivedQty));
        String oldStatus = po.getStatus();
        po.setStatus(po.getReceivedQty().compareTo(po.getOrderedQty()) >= 0 ? "RECEIVED" : "PARTIALLY_RECEIVED");
        poRepo.save(po);
        auditService.logStatus("PURCHASE_ORDER", po.getId(), oldStatus, po.getStatus(), "Goods receipt posted: +" + req.receivedQty);

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("purchaseOrder", po);
        result.put("balance", bal);
        return ApiResponse.ok("Goods receipt posted and batch barcode generated", result);
    }

    public static class StockIssueRequest {
        public Long salesOrderId;
        public Long warehouseId = 1L;
        @NotNull public Long itemId;
        @NotNull @Positive public BigDecimal quantity;
        public String referenceNumber = "PRO-ISSUE";
    }

    @PostMapping("/inventory/issues")
    @PreAuthorize("hasAnyAuthority('WAREHOUSE_OFFICER','PRODUCTION_MANAGER','ERP_ADMIN')")
    public ApiResponse<String> issueMaterial(@Valid @RequestBody StockIssueRequest req) {
        inventoryService.consumeOrIssueToProduction(req.salesOrderId, req.warehouseId, req.itemId, req.quantity, req.referenceNumber);
        return ApiResponse.ok("Material issued to production", "OK");
    }

    public static class TransferRequest {
        @NotNull public Long fromWarehouseId;
        @NotNull public Long toWarehouseId;
        @NotNull public Long itemId;
        @NotNull @Positive public BigDecimal quantity;
        public String referenceNumber = "TRF-001";
    }

    @PostMapping("/inventory/transfers")
    @PreAuthorize("hasAnyAuthority('WAREHOUSE_OFFICER','ERP_ADMIN')")
    @Transactional
    public ApiResponse<String> transfer(@Valid @RequestBody TransferRequest req) {
        if (req.fromWarehouseId.equals(req.toWarehouseId)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_WAREHOUSE", "Source and target warehouses must differ");
        }
        inventoryService.postMovement(req.fromWarehouseId, req.itemId, "TRANSFER_OUT", req.quantity.negate(), null,
                "TRANSFER", req.referenceNumber, "Transfer out to WH#" + req.toWarehouseId);
        inventoryService.postMovement(req.toWarehouseId, req.itemId, "TRANSFER_IN", req.quantity, null,
                "TRANSFER", req.referenceNumber, "Transfer in from WH#" + req.fromWarehouseId);
        return ApiResponse.ok("Stock transfer completed", "OK");
    }
}
// inventory update on 2023-08-07
// inventory update on 2024-07-25
// inventory update on 2023-11-15
// inventory update on 2024-03-05
// inventory update on 2024-04-19
// inventory update on 2024-05-24
// inventory update on 2024-06-26
// inventory update on 2024-10-01
