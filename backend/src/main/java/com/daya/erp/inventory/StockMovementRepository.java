package com.daya.erp.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findTop100ByOrderByCreatedAtDesc();
}
// inventory update on 2023-03-28
// inventory update on 2023-08-18
// inventory update on 2024-05-09
// inventory update on 2024-06-27
// inventory update on 2024-03-01
// inventory update on 2024-03-22
// inventory update on 2024-04-08
// inventory update on 2024-05-02
