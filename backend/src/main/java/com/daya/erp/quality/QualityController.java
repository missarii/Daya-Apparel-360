package com.daya.erp.quality;

import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class QualityController {

    private final QualityInspectionRepository inspRepo;
    private final NcrRecordRepository ncrRepo;
    private final AuditService auditService;

    public QualityController(QualityInspectionRepository inspRepo, NcrRecordRepository ncrRepo, AuditService auditService) {
        this.inspRepo = inspRepo;
        this.ncrRepo = ncrRepo;
        this.auditService = auditService;
    }

    @GetMapping("/quality-inspections")
    public ApiResponse<List<QualityInspection>> listInspections() {
        return ApiResponse.ok(inspRepo.findAllByOrderByIdDesc());
    }

    public static class CreateInspectionRequest {
        public Long salesOrderId = 1L;
        @NotNull public Long productionOrderId;
        public String productionLine = "LINE-A1";
        @NotBlank public String stage; // INCOMING, FABRIC, CUTTING, SEWING, FINAL
        @NotNull @Positive public Integer inspectedQty;
        @NotNull public Integer defectiveQty;
        public String defectCategory = "STITCHING";
        public String notes = "";
    }

    @PostMapping("/quality-inspections")
    @PreAuthorize("hasAnyAuthority('QUALITY_INSPECTOR','ERP_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public ApiResponse<Map<String, Object>> recordInspection(@Valid @RequestBody CreateInspectionRequest req) {
        if (req.defectiveQty < 0 || req.defectiveQty > req.inspectedQty) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_QTY", "Defective qty must be between 0 and inspected qty");
        }
        BigDecimal defectRate = BigDecimal.valueOf(req.defectiveQty)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(req.inspectedQty), 2, RoundingMode.HALF_UP);
        boolean failed = defectRate.compareTo(BigDecimal.valueOf(2.50)) > 0;

        QualityInspection qi = new QualityInspection();
        qi.setInspectionNumber(String.format("QI-2024-%04d", inspRepo.count() + 1));
        qi.setSalesOrderId(req.salesOrderId);
        qi.setProductionOrderId(req.productionOrderId);
        qi.setProductionLine(req.productionLine);
        qi.setStage(req.stage);
        qi.setInspectorName(auditService.currentUsername());
        qi.setInspectedQty(req.inspectedQty);
        qi.setDefectiveQty(req.defectiveQty);
        qi.setDefectRatePct(defectRate);
        qi.setDefectCategory(req.defectCategory);
        qi.setResult(failed ? "FAILED" : "PASSED");
        qi.setNotes(req.notes);
        QualityInspection savedQi = inspRepo.save(qi);

        NcrRecord ncr = null;
        if (failed) {
            ncr = new NcrRecord();
            ncr.setNcrNumber(String.format("NCR-2024-%04d", ncrRepo.count() + 1));
            ncr.setInspectionId(savedQi.getId());
            ncr.setProductionOrderId(req.productionOrderId);
            ncr.setProductionLine(req.productionLine);
            ncr.setSeverity(defectRate.compareTo(BigDecimal.valueOf(5.0)) >= 0 ? "CRITICAL" : "MAJOR");
            ncr.setIssueDescription(String.format("%s inspection failed (%s%% defect rate - %s)",
                    req.stage, defectRate, req.defectCategory));
            ncr.setStatus("OPEN");
            ncr = ncrRepo.save(ncr);
            auditService.logStatus("NCR", ncr.getId(), "NEW", "OPEN", "Auto-opened from " + savedQi.getInspectionNumber());
        }

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("inspection", savedQi);
        result.put("autoCreatedNcr", ncr);
        return ApiResponse.ok("Quality inspection recorded (" + savedQi.getResult() + ")", result);
    }

    @GetMapping("/ncr")
    public ApiResponse<List<NcrRecord>> listNcrs() {
        return ApiResponse.ok(ncrRepo.findAllByOrderByIdDesc());
    }

    public static class CapaRequest {
        @NotBlank public String rootCause;
        @NotBlank public String correctiveAction;
        public String preventiveAction = "Hourly inline needle & tension audit";
    }

    @PostMapping("/ncr/{id}/capa")
    @PreAuthorize("hasAnyAuthority('QUALITY_INSPECTOR','PRODUCTION_MANAGER','ERP_ADMIN')")
    public ApiResponse<NcrRecord> updateCapa(@PathVariable Long id, @Valid @RequestBody CapaRequest req) {
        NcrRecord ncr = ncrRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "NCR not found"));
        String old = ncr.getStatus();
        ncr.setRootCause(req.rootCause);
        ncr.setCorrectiveAction(req.correctiveAction);
        ncr.setPreventiveAction(req.preventiveAction);
        ncr.setStatus("CAPA_IMPLEMENTED");
        ncrRepo.save(ncr);
        auditService.logStatus("NCR", ncr.getId(), old, "CAPA_IMPLEMENTED", "CAPA documented");
        return ApiResponse.ok("CAPA recorded on NCR", ncr);
    }

    @PostMapping("/ncr/{id}/close")
    @PreAuthorize("hasAnyAuthority('QUALITY_INSPECTOR','ERP_ADMIN')")
    public ApiResponse<NcrRecord> closeNcr(@PathVariable Long id) {
        NcrRecord ncr = ncrRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "NCR not found"));
        String old = ncr.getStatus();
        ncr.setStatus("CLOSED");
        ncrRepo.save(ncr);
        auditService.logStatus("NCR", ncr.getId(), old, "CLOSED", "Verified & closed by QA");
        return ApiResponse.ok("NCR closed", ncr);
    }
}
