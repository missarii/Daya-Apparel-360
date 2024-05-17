package com.daya.erp.project;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import com.daya.erp.maintenance.MachineAsset;
import com.daya.erp.maintenance.MachineAssetRepository;
import com.daya.erp.maintenance.MaintenanceOrder;
import com.daya.erp.maintenance.MaintenanceOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ProjectMaintenanceController {

    private final OrderProjectRepository projectRepo;
    private final MachineAssetRepository assetRepo;
    private final MaintenanceOrderRepository maintRepo;
    private final AuditService auditService;

    public ProjectMaintenanceController(OrderProjectRepository projectRepo, MachineAssetRepository assetRepo,
                                        MaintenanceOrderRepository maintRepo, AuditService auditService) {
        this.projectRepo = projectRepo;
        this.assetRepo = assetRepo;
        this.maintRepo = maintRepo;
        this.auditService = auditService;
    }

    @GetMapping("/projects")
    public ApiResponse<List<OrderProject>> listProjects() {
        return ApiResponse.ok(projectRepo.findAll());
    }

    public static class MilestoneStatusReq {
        @NotBlank public String status;
    }

    @PatchMapping("/projects/{projectId}/milestones/{milestoneId}")
    @PreAuthorize("hasAnyAuthority('SALES_MANAGER','PRODUCTION_MANAGER','ERP_ADMIN','EXECUTIVE')")
    public ApiResponse<OrderProject> updateMilestone(@PathVariable Long projectId, @PathVariable Long milestoneId,
                                                     @Valid @RequestBody MilestoneStatusReq req) {
        OrderProject p = projectRepo.findById(projectId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Project not found"));
        ProjectMilestone m = p.getMilestones().stream().filter(x -> x.getId().equals(milestoneId)).findFirst()
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Milestone not found"));
        m.setStatus(req.status);
        projectRepo.save(p);
        return ApiResponse.ok("Milestone updated", p);
    }

    @GetMapping("/assets")
    public ApiResponse<List<MachineAsset>> listAssets() {
        return ApiResponse.ok(assetRepo.findAll());
    }

    public static class LogHoursRequest {
        @NotNull @Positive public Integer additionalHours;
    }

    @PostMapping("/assets/{id}/log-hours")
    @PreAuthorize("hasAnyAuthority('PRODUCTION_MANAGER','ERP_ADMIN')")
    @Transactional
    public ApiResponse<Map<String, Object>> logOperatingHours(@PathVariable Long id, @Valid @RequestBody LogHoursRequest req) {
        MachineAsset asset = assetRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Asset not found"));
        asset.setCurrentOperatingHours(asset.getCurrentOperatingHours() + req.additionalHours);

        MaintenanceOrder triggeredWo = null;
        if (asset.getCurrentOperatingHours() >= asset.getNextPmHours() && !"PM_DUE".equals(asset.getStatus())) {
            asset.setStatus("PM_DUE");
            MaintenanceOrder wo = new MaintenanceOrder();
            wo.setWorkOrderNumber(String.format("MNT-2024-%04d", maintRepo.count() + 1));
            wo.setAssetId(asset.getId());
            wo.setOrderType("PREVENTIVE");
            wo.setDescription(String.format("500-hr Preventive Maintenance threshold reached (%d hrs) for %s",
                    asset.getCurrentOperatingHours(), asset.getAssetCode()));
            wo.setStatus("OPEN");
            triggeredWo = maintRepo.save(wo);
            auditService.logAction("PM_THRESHOLD_TRIGGER", "MACHINE_ASSET", asset.getId(),
                    "Triggered PM Work Order " + triggeredWo.getWorkOrderNumber());
        }
        assetRepo.save(asset);

        Map<String, Object> res = new LinkedHashMap<String, Object>();
        res.put("asset", asset);
        res.put("triggeredWorkOrder", triggeredWo);
        return ApiResponse.ok("Operating hours updated", res);
    }

    @GetMapping("/maintenance-orders")
    public ApiResponse<List<MaintenanceOrder>> listMaintOrders() {
        return ApiResponse.ok(maintRepo.findAllByOrderByIdDesc());
    }

    public static class CreateMaintOrderRequest {
        @NotNull public Long assetId;
        public String orderType = "BREAKDOWN";
        @NotBlank public String description;
        public BigDecimal downtimeHours = BigDecimal.ONE;
        public BigDecimal sparePartsCost = new BigDecimal("45.00");
        public BigDecimal laborCost = new BigDecimal("25.00");
    }

    @PostMapping("/maintenance-orders")
    @PreAuthorize("hasAnyAuthority('PRODUCTION_MANAGER','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MaintenanceOrder> createMaintOrder(@Valid @RequestBody CreateMaintOrderRequest req) {
        MachineAsset asset = assetRepo.findById(req.assetId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Asset not found"));
        if ("BREAKDOWN".equals(req.orderType)) {
            asset.setStatus("UNDER_MAINTENANCE");
            assetRepo.save(asset);
        }
        MaintenanceOrder wo = new MaintenanceOrder();
        wo.setWorkOrderNumber(String.format("MNT-2024-%04d", maintRepo.count() + 1));
        wo.setAssetId(asset.getId());
        wo.setOrderType(req.orderType);
        wo.setDescription(req.description);
        wo.setDowntimeHours(req.downtimeHours);
        wo.setSparePartsCost(req.sparePartsCost);
        wo.setLaborCost(req.laborCost);
        wo.setStatus("OPEN");
        MaintenanceOrder saved = maintRepo.save(wo);
        return ApiResponse.ok("Maintenance work order created", saved);
    }

    @PostMapping("/maintenance-orders/{id}/complete")
    @PreAuthorize("hasAnyAuthority('PRODUCTION_MANAGER','ERP_ADMIN')")
    @Transactional
    public ApiResponse<MaintenanceOrder> completeMaintOrder(@PathVariable Long id) {
        MaintenanceOrder wo = maintRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Maintenance order not found"));
        wo.setStatus("COMPLETED");
        maintRepo.save(wo);
        assetRepo.findById(wo.getAssetId()).ifPresent(a -> {
            a.setStatus("OPERATIONAL");
            if ("PREVENTIVE".equals(wo.getOrderType())) {
                a.setLastPmHours(a.getCurrentOperatingHours());
            }
            assetRepo.save(a);
        });
        return ApiResponse.ok("Maintenance work order completed & machine operational", wo);
    }
}
// project update on 2024-03-20
// project update on 2024-05-28
// project update on 2024-05-17
