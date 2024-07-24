package com.daya.erp.purchasing;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PurchaseRequisitionRepository extends JpaRepository<PurchaseRequisition, Long> {
    List<PurchaseRequisition> findAllByOrderByIdDesc();
    List<PurchaseRequisition> findBySalesOrderId(Long salesOrderId);
}
// purchasing update on 2023-11-12
// purchasing update on 2024-01-03
// purchasing update on 2024-07-04
// purchasing update on 2023-04-03
// purchasing update on 2023-09-23
// purchasing update on 2024-07-24
