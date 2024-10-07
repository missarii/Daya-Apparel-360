package com.daya.erp.export;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import com.daya.erp.project.OrderProjectRepository;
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
public class ExportController {

    private final PackingListRepository packingRepo;
    private final ShipmentRepository shipmentRepo;
    private final SalesOrderRepository orderRepo;
    private final OrderProjectRepository projectRepo;
    private final AuditService auditService;

    public ExportController(PackingListRepository packingRepo, ShipmentRepository shipmentRepo,
                            SalesOrderRepository orderRepo, OrderProjectRepository projectRepo,
                            AuditService auditService) {
        this.packingRepo = packingRepo;
        this.shipmentRepo = shipmentRepo;
        this.orderRepo = orderRepo;
        this.projectRepo = projectRepo;
        this.auditService = auditService;
    }

    @GetMapping("/packing-lists")
    public ApiResponse<List<PackingList>> listPackingLists() {
        return ApiResponse.ok(packingRepo.findAllByOrderByIdDesc());
    }

    public static class CreatePackingListRequest {
        @NotNull public Long salesOrderId;
        @NotNull @Positive public Integer totalGarments;
        @NotNull @Positive public Integer cartonCount;
        public BigDecimal grossWeightKg = new BigDecimal("4250.00");
        public BigDecimal netWeightKg = new BigDecimal("4000.00");
        public BigDecimal volumeCbm = new BigDecimal("28.50");
    }

    @PostMapping("/packing-lists")
    @PreAuthorize("hasAnyAuthority('WAREHOUSE_OFFICER','SALES_MANAGER','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PackingList> createPackingList(@Valid @RequestBody CreatePackingListRequest req) {
        PackingList pl = new PackingList();
        pl.setPackingListNumber(String.format("PKL-2024-%04d", packingRepo.count() + 1));
        pl.setSalesOrderId(req.salesOrderId);
        pl.setTotalGarments(req.totalGarments);
        pl.setCartonCount(req.cartonCount);
        pl.setGrossWeightKg(req.grossWeightKg);
        pl.setNetWeightKg(req.netWeightKg);
        pl.setVolumeCbm(req.volumeCbm);
        PackingList saved = packingRepo.save(pl);
        auditService.logAction("CREATE_PACKING_LIST", "PACKING_LIST", saved.getId(), "Packed " + req.cartonCount + " cartons");
        return ApiResponse.ok("Packing list generated", saved);
    }

    @GetMapping("/shipments")
    public ApiResponse<List<Shipment>> listShipments() {
        return ApiResponse.ok(shipmentRepo.findAllByOrderByIdDesc());
    }

    public static class CreateShipmentRequest {
        @NotNull public Long salesOrderId;
        public Long packingListId;
        public String incoterm = "FOB Colombo";
        public String containerNumber = "MSCU-908412-7";
        public String vesselOrFlight = "MV Horizon Express V.204";
        public String destinationPort = "Felixstowe, UK";
        public LocalDate plannedDispatchDate = LocalDate.now().plusDays(2);
    }

    @PostMapping("/shipments")
    @PreAuthorize("hasAnyAuthority('WAREHOUSE_OFFICER','SALES_MANAGER','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Shipment> createShipment(@Valid @RequestBody CreateShipmentRequest req) {
        Shipment s = new Shipment();
        s.setShipmentNumber(String.format("SHP-2024-%04d", shipmentRepo.count() + 1));
        s.setSalesOrderId(req.salesOrderId);
        s.setPackingListId(req.packingListId);
        s.setIncoterm(req.incoterm);
        s.setContainerNumber(req.containerNumber);
        s.setVesselOrFlight(req.vesselOrFlight);
        s.setDestinationPort(req.destinationPort);
        s.setPlannedDispatchDate(req.plannedDispatchDate);
        s.setStatus("BOOKED");
        Shipment saved = shipmentRepo.save(s);
        auditService.logStatus("SHIPMENT", saved.getId(), "NEW", "BOOKED", "Booked " + saved.getContainerNumber());
        return ApiResponse.ok("Shipment booked", saved);
    }

    @PostMapping("/shipments/{id}/dispatch")
    @PreAuthorize("hasAnyAuthority('WAREHOUSE_OFFICER','ERP_ADMIN')")
    @Transactional
    public ApiResponse<Shipment> dispatchShipment(@PathVariable Long id) {
        Shipment s = shipmentRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Shipment not found"));
        String old = s.getStatus();
        LocalDate dispatchDate = LocalDate.now();
        s.setActualDispatchDate(dispatchDate);
        s.setStatus("DISPATCHED");

        SalesOrder so = orderRepo.findById(s.getSalesOrderId()).orElse(null);
        if (so != null) {
            s.setOnTime(!dispatchDate.isAfter(so.getRequiredDeliveryDate()));
            String oldOrderStatus = so.getStatus();
            so.setStatus("COMPLETED");
            orderRepo.save(so);
            auditService.logStatus("SALES_ORDER", so.getId(), oldOrderStatus, "COMPLETED", "Export shipment dispatched: " + s.getShipmentNumber());
        } else {
            s.setOnTime(true);
        }
        shipmentRepo.save(s);
        auditService.logStatus("SHIPMENT", s.getId(), old, "DISPATCHED", "Dispatched on " + dispatchDate);

        projectRepo.findBySalesOrderId(s.getSalesOrderId()).ifPresent(p -> {
            p.getMilestones().forEach(m -> m.setStatus("COMPLETED"));
            p.setStatus("COMPLETED");
            projectRepo.save(p);
        });

        return ApiResponse.ok("Shipment dispatched & Sales Order completed", s);
    }

    @PostMapping("/shipments/{id}/deliver")
    @PreAuthorize("hasAnyAuthority('WAREHOUSE_OFFICER','SALES_MANAGER','ERP_ADMIN')")
    public ApiResponse<Shipment> deliverShipment(@PathVariable Long id) {
        Shipment s = shipmentRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Shipment not found"));
        String old = s.getStatus();
        s.setStatus("DELIVERED");
        shipmentRepo.save(s);
        auditService.logStatus("SHIPMENT", s.getId(), old, "DELIVERED", "Buyer delivery confirmed");
        return ApiResponse.ok("Delivery confirmed", s);
    }
}
// export update on 2024-03-17
// export update on 2024-01-29
// export update on 2024-02-19
// export update on 2024-04-16
// export update on 2024-08-20
// export update on 2024-10-07
