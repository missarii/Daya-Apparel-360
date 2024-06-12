package com.daya.erp.quality;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QualityInspectionRepository extends JpaRepository<QualityInspection, Long> {
    List<QualityInspection> findAllByOrderByIdDesc();
}
// quality update on 2023-08-30
// quality update on 2023-09-11
// quality update on 2024-05-27
// quality update on 2024-10-14
// quality update on 2023-11-22
// quality update on 2023-11-23
// quality update on 2024-02-16
// quality update on 2024-06-12
