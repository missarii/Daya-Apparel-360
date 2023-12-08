package com.daya.erp.support;

import com.daya.erp.common.audit.AuditLog;
import com.daya.erp.common.audit.AuditLogRepository;
import com.daya.erp.common.audit.AuditService;
import com.daya.erp.common.audit.StatusHistory;
import com.daya.erp.common.audit.StatusHistoryRepository;
import com.daya.erp.common.exception.BusinessException;
import com.daya.erp.common.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class SupportController {

    private final SupportTicketRepository ticketRepo;
    private final ReleaseRecordRepository releaseRepo;
    private final AuditLogRepository auditLogRepo;
    private final StatusHistoryRepository statusHistoryRepo;
    private final AuditService auditService;

    public SupportController(SupportTicketRepository ticketRepo, ReleaseRecordRepository releaseRepo,
                             AuditLogRepository auditLogRepo, StatusHistoryRepository statusHistoryRepo,
                             AuditService auditService) {
        this.ticketRepo = ticketRepo;
        this.releaseRepo = releaseRepo;
        this.auditLogRepo = auditLogRepo;
        this.statusHistoryRepo = statusHistoryRepo;
        this.auditService = auditService;
    }

    @GetMapping("/support-tickets")
    public ApiResponse<List<SupportTicket>> listTickets() {
        return ApiResponse.ok(ticketRepo.findAllByOrderByIdDesc());
    }

    public static class CreateTicketRequest {
        @NotBlank public String moduleName;
        public String priority = "MEDIUM";
        @NotBlank public String title;
        @NotBlank public String description;
    }

    @PostMapping("/support-tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SupportTicket> createTicket(@Valid @RequestBody CreateTicketRequest req) {
        SupportTicket t = new SupportTicket();
        t.setTicketNumber(String.format("TKT-2024-%04d", ticketRepo.count() + 1));
        t.setModuleName(req.moduleName);
        t.setPriority(req.priority);
        t.setTitle(req.title);
        t.setDescription(req.description);
        t.setReportedBy(auditService.currentUsername());
        t.setStatus("OPEN");
        SupportTicket saved = ticketRepo.save(t);
        auditService.logStatus("SUPPORT_TICKET", saved.getId(), "NEW", "OPEN", saved.getTitle());
        return ApiResponse.ok("Support ticket submitted", saved);
    }

    public static class UpdateTicketStatusReq {
        @NotBlank public String status;
    }

    @PatchMapping("/support-tickets/{id}/status")
    public ApiResponse<SupportTicket> updateTicketStatus(@PathVariable Long id, @Valid @RequestBody UpdateTicketStatusReq req) {
        SupportTicket t = ticketRepo.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Ticket not found"));
        String old = t.getStatus();
        t.setStatus(req.status);
        ticketRepo.save(t);
        auditService.logStatus("SUPPORT_TICKET", t.getId(), old, req.status, "Ticket workflow updated");
        return ApiResponse.ok("Ticket status updated", t);
    }

    @GetMapping("/releases")
    public ApiResponse<List<ReleaseRecord>> listReleases() {
        return ApiResponse.ok(releaseRepo.findAllByOrderByIdDesc());
    }

    @GetMapping("/audit-logs")
    public ApiResponse<List<AuditLog>> listAuditLogs() {
        return ApiResponse.ok(auditLogRepo.findTop100ByOrderByCreatedAtDesc());
    }

    @GetMapping("/status-history")
    public ApiResponse<List<StatusHistory>> listStatusHistory() {
        return ApiResponse.ok(statusHistoryRepo.findTop100ByOrderByChangedAtDesc());
    }
}
// support update on 2024-02-22
// support update on 2024-05-02
// support update on 2024-07-29
// support update on 2024-08-21
// support update on 2023-12-08
