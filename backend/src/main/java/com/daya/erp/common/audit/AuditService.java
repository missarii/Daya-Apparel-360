package com.daya.erp.common.audit;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final AuditLogRepository auditRepo;
    private final StatusHistoryRepository statusRepo;

    public AuditService(AuditLogRepository auditRepo, StatusHistoryRepository statusRepo) {
        this.auditRepo = auditRepo;
        this.statusRepo = statusRepo;
    }

    public String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return auth.getName();
        }
        return "system";
    }

    public void logAction(String action, String entityName, Long entityId, String details) {
        auditRepo.save(new AuditLog(currentUsername(), action, entityName, entityId, details));
    }

    public void logStatus(String entityName, Long entityId, String oldStatus, String newStatus, String notes) {
        String user = currentUsername();
        statusRepo.save(new StatusHistory(entityName, entityId, oldStatus, newStatus, user, notes));
        auditRepo.save(new AuditLog(user, "STATUS_CHANGE", entityName, entityId,
                oldStatus + " -> " + newStatus + (notes != null ? " (" + notes + ")" : "")));
    }
}
// common update on 2023-09-22
// common update on 2024-06-14
// common update on 2024-10-06
// common update on 2023-03-09
// common update on 2023-03-14
// common update on 2023-04-20
// common update on 2024-02-06
// common update on 2024-10-18
