package com.daya.erp.project;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OrderProjectRepository extends JpaRepository<OrderProject, Long> {
    Optional<OrderProject> findBySalesOrderId(Long salesOrderId);
}
// project update on 2024-04-28
// project update on 2024-05-01
// project update on 2024-06-05
// project update on 2023-11-25
// project update on 2024-06-24
// project update on 2024-10-21
