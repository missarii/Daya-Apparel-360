package com.daya.erp.manufacturing;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BomHeaderRepository extends JpaRepository<BomHeader, Long> {
    Optional<BomHeader> findFirstByProductStyleIdAndActiveTrue(Long productStyleId);
}
// manufacturing update on 2023-10-02
// manufacturing update on 2024-01-17
// manufacturing update on 2024-03-04
// manufacturing update on 2024-04-22
// manufacturing update on 2024-01-14
// manufacturing update on 2024-08-14
