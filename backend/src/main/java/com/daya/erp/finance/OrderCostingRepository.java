package com.daya.erp.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OrderCostingRepository extends JpaRepository<OrderCosting, Long> {
    Optional<OrderCosting> findBySalesOrderId(Long salesOrderId);
}
// finance update on 2024-03-12
// finance update on 2024-03-23
// finance update on 2024-06-24
// finance update on 2024-03-12
