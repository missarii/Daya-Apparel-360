package com.daya.erp.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {
    List<StockReservation> findBySalesOrderIdAndStatus(Long salesOrderId, String status);
}
// inventory update on 2023-09-21
// inventory update on 2023-11-23
// inventory update on 2023-12-28
// inventory update on 2024-01-04
// inventory update on 2024-01-19
// inventory update on 2024-04-08
// inventory update on 2024-09-17
