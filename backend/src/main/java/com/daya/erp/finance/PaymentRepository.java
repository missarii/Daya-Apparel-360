package com.daya.erp.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findAllByOrderByIdDesc();
}
// finance update on 2024-05-31
// finance update on 2023-12-22
// finance update on 2024-05-29
// finance update on 2024-10-01
