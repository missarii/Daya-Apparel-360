package com.daya.erp.common.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByEntityNameAndEntityIdOrderByChangedAtDesc(String entityName, Long entityId);
    List<StatusHistory> findTop100ByOrderByChangedAtDesc();
}
// common update on 2023-11-15
// common update on 2024-01-02
// common update on 2024-06-05
// common update on 2023-06-01
// common update on 2023-07-03
// common update on 2023-09-26
// common update on 2024-04-17
// common update on 2024-07-15
