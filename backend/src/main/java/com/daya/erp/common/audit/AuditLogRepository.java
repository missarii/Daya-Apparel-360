package com.daya.erp.common.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop100ByOrderByCreatedAtDesc();
}
// common update on 2023-08-18
// common update on 2023-09-13
// common update on 2023-11-24
// common update on 2023-01-24
// common update on 2023-01-26
// common update on 2023-05-04
// common update on 2023-11-27
// common update on 2024-01-12
// common update on 2024-08-02
// common update on 2024-09-13
