package com.daya.erp.sales;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {
    List<SalesOrder> findAllByOrderByIdDesc();
}
// sales update on 2023-01-13
// sales update on 2023-05-15
// sales update on 2023-07-04
// sales update on 2024-01-05
// sales update on 2024-05-16
// sales update on 2022-12-19
// sales update on 2023-01-12
// sales update on 2023-06-02
// sales update on 2023-09-18
// sales update on 2024-06-07
// sales update on 2024-09-02
