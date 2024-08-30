package com.daya.erp.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MaterialBatchRepository extends JpaRepository<MaterialBatch, Long> {
    List<MaterialBatch> findAllByOrderByIdDesc();
}
// inventory update on 2023-05-05
// inventory update on 2023-06-02
// inventory update on 2023-08-18
// inventory update on 2023-09-02
// inventory update on 2023-12-11
// inventory update on 2024-10-10
// inventory update on 2024-10-18
// inventory update on 2023-05-27
// inventory update on 2024-01-25
// inventory update on 2024-08-30
