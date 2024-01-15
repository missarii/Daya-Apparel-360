package com.daya.erp.purchasing;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findAllByOrderByIdDesc();
}
// purchasing update on 2023-11-07
// purchasing update on 2024-05-13
// purchasing update on 2024-08-08
// purchasing update on 2023-07-19
// purchasing update on 2023-11-04
// purchasing update on 2024-01-15
