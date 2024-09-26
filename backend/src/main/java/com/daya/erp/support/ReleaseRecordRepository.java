package com.daya.erp.support;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReleaseRecordRepository extends JpaRepository<ReleaseRecord, Long> {
    List<ReleaseRecord> findAllByOrderByIdDesc();
}
// support update on 2024-01-12
// support update on 2024-04-05
// support update on 2024-10-06
// support update on 2023-12-13
// support update on 2024-09-26
