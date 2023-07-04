package com.daya.erp.quality;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NcrRecordRepository extends JpaRepository<NcrRecord, Long> {
    List<NcrRecord> findAllByOrderByIdDesc();
}
// quality update on 2024-08-14
