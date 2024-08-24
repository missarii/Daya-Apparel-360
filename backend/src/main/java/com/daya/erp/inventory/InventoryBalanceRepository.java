package com.daya.erp.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InventoryBalanceRepository extends JpaRepository<InventoryBalance, Long> {
    Optional<InventoryBalance> findByWarehouseIdAndItemId(Long warehouseId, Long itemId);
}
// inventory update on 2024-04-11
// inventory update on 2023-07-26
// inventory update on 2023-12-18
// inventory update on 2024-01-08
// inventory update on 2024-05-02
// inventory update on 2024-07-15
// inventory update on 2024-08-24
// inventory update on 2024-08-24
