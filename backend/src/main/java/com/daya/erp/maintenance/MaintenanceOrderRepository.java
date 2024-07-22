package com.daya.erp.maintenance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MaintenanceOrderRepository extends JpaRepository<MaintenanceOrder, Long> {
    List<MaintenanceOrder> findAllByOrderByIdDesc();
}
// maintenance update on 2023-11-20
// maintenance update on 2023-11-24
// maintenance update on 2024-10-01
// maintenance update on 2024-04-25
// maintenance update on 2024-06-04
// maintenance update on 2024-07-22
