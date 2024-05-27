package com.daya.erp.inventory;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryBalanceRepository balanceRepo;
    private final StockMovementRepository movementRepo;
    private final MaterialBatchRepository batchRepo;
    private final StockReservationRepository reservationRepo;
    private final AuditService auditService;

    public InventoryService(InventoryBalanceRepository balanceRepo, StockMovementRepository movementRepo,
                            MaterialBatchRepository batchRepo, StockReservationRepository reservationRepo,
                            AuditService auditService) {
        this.balanceRepo = balanceRepo;
        this.movementRepo = movementRepo;
        this.batchRepo = batchRepo;
        this.reservationRepo = reservationRepo;
        this.auditService = auditService;
    }

    public BigDecimal getTotalAvailableForItem(Long itemId) {
        return balanceRepo.findAll().stream()
                .filter(b -> b.getItemId().equals(itemId))
                .map(InventoryBalance::getAvailableQty)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public InventoryBalance postMovement(Long warehouseId, Long itemId, String movementType,
                                         BigDecimal qtyDelta, BigDecimal unitCost,
                                         String refType, String refNumber, String notes) {
        if (qtyDelta == null || qtyDelta.compareTo(BigDecimal.ZERO) == 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_QTY", "Quantity delta must not be zero");
        }
        InventoryBalance bal = balanceRepo.findByWarehouseIdAndItemId(warehouseId, itemId)
                .orElseGet(() -> new InventoryBalance(warehouseId, itemId, BigDecimal.ZERO, BigDecimal.ZERO,
                        unitCost != null ? unitCost : BigDecimal.ZERO));

        BigDecimal newOnHand = bal.getOnHandQty().add(qtyDelta);
        if (newOnHand.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(HttpStatus.CONFLICT, "INSUFFICIENT_STOCK",
                    "Insufficient on-hand stock for item " + itemId + " in warehouse " + warehouseId);
        }

        // Update Weighted Average Cost (WAC) on positive stock receipt
        if (qtyDelta.compareTo(BigDecimal.ZERO) > 0 && unitCost != null && unitCost.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal oldVal = bal.getOnHandQty().multiply(bal.getAvgUnitCost());
            BigDecimal newVal = qtyDelta.multiply(unitCost);
            bal.setAvgUnitCost(oldVal.add(newVal).divide(newOnHand, 4, RoundingMode.HALF_UP));
        }

        bal.setOnHandQty(newOnHand);
        InventoryBalance saved = balanceRepo.save(bal);

        movementRepo.save(new StockMovement(warehouseId, itemId, movementType, qtyDelta,
                unitCost != null ? unitCost : saved.getAvgUnitCost(),
                refType, refNumber, notes, auditService.currentUsername()));

        if ("GOODS_RECEIPT".equals(movementType)) {
            String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            batchRepo.save(new MaterialBatch(
                    "BAT-" + refNumber + "-" + suffix,
                    "BC-" + itemId + "-" + suffix,
                    itemId, warehouseId, "RACK-A1", qtyDelta));
        }
        return saved;
    }

    @Transactional
    public void reserveForOrder(Long salesOrderId, Long itemId, Long warehouseId, BigDecimal requiredQty) {
        InventoryBalance bal = balanceRepo.findByWarehouseIdAndItemId(warehouseId, itemId).orElse(null);
        if (bal == null || bal.getAvailableQty().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        BigDecimal toReserve = bal.getAvailableQty().min(requiredQty);
        if (toReserve.compareTo(BigDecimal.ZERO) > 0) {
            bal.setReservedQty(bal.getReservedQty().add(toReserve));
            balanceRepo.save(bal);
            reservationRepo.save(new StockReservation(salesOrderId, itemId, warehouseId, toReserve, "ACTIVE"));
        }
    }

    @Transactional
    public void releaseOrderReservations(Long salesOrderId) {
        for (StockReservation res : reservationRepo.findBySalesOrderIdAndStatus(salesOrderId, "ACTIVE")) {
            balanceRepo.findByWarehouseIdAndItemId(res.getWarehouseId(), res.getItemId()).ifPresent(bal -> {
                BigDecimal updated = bal.getReservedQty().subtract(res.getReservedQty()).max(BigDecimal.ZERO);
                bal.setReservedQty(updated);
                balanceRepo.save(bal);
            });
            res.setStatus("RELEASED");
            reservationRepo.save(res);
        }
    }

    @Transactional
    public void consumeOrIssueToProduction(Long salesOrderId, Long warehouseId, Long itemId, BigDecimal qty, String refNumber) {
        InventoryBalance bal = balanceRepo.findByWarehouseIdAndItemId(warehouseId, itemId)
                .orElseThrow(() -> new BusinessException(HttpStatus.CONFLICT, "INSUFFICIENT_STOCK", "No stock balance found"));

        if (salesOrderId != null) {
            BigDecimal remainingToUnreserve = qty;
            for (StockReservation res : reservationRepo.findBySalesOrderIdAndStatus(salesOrderId, "ACTIVE")) {
                if (res.getItemId().equals(itemId) && remainingToUnreserve.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal consume = res.getReservedQty().min(remainingToUnreserve);
                    bal.setReservedQty(bal.getReservedQty().subtract(consume).max(BigDecimal.ZERO));
                    res.setReservedQty(res.getReservedQty().subtract(consume));
                    if (res.getReservedQty().compareTo(BigDecimal.ZERO) <= 0) {
                        res.setStatus("CONSUMED");
                    }
                    reservationRepo.save(res);
                    remainingToUnreserve = remainingToUnreserve.subtract(consume);
                }
            }
            balanceRepo.save(bal);
        }
        postMovement(warehouseId, itemId, "MATERIAL_ISSUE", qty.negate(), bal.getAvgUnitCost(),
                "PRODUCTION_ORDER", refNumber, "Issued to production");
    }
}
// inventory update on 2023-05-17
// inventory update on 2024-01-19
// inventory update on 2024-03-31
// inventory update on 2024-08-30
// inventory update on 2024-05-21
// inventory update on 2024-05-27
