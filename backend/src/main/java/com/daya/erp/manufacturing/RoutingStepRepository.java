package com.daya.erp.manufacturing;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoutingStepRepository extends JpaRepository<RoutingStep, Long> {
    List<RoutingStep> findByProductStyleIdOrderBySequenceNoAsc(Long productStyleId);
}
// manufacturing update on 2023-08-05
// manufacturing update on 2023-12-11
// manufacturing update on 2024-04-09
// manufacturing update on 2024-05-09
// manufacturing update on 2024-09-03
// manufacturing update on 2023-07-13
// manufacturing update on 2024-03-04
// manufacturing update on 2024-04-29
// manufacturing update on 2024-04-30
// manufacturing update on 2024-09-16
