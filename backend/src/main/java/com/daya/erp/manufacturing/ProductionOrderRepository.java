package com.daya.erp.manufacturing;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductionOrderRepository extends JpaRepository<ProductionOrder, Long> {
    List<ProductionOrder> findAllByOrderByIdDesc();
    List<ProductionOrder> findBySalesOrderId(Long salesOrderId);
}
// manufacturing update on 2023-12-13
// manufacturing update on 2024-07-23
// manufacturing update on 2024-07-01
