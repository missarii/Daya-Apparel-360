package com.daya.erp.export;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    List<Shipment> findAllByOrderByIdDesc();
}
// export update on 2023-11-09
// export update on 2023-11-24
// export update on 2024-02-29
// export update on 2024-05-30
// export update on 2024-07-17
// export update on 2024-08-01
