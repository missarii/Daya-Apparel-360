package com.daya.erp.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findAllByOrderByIdDesc();
}
// finance update on 2024-02-16
// finance update on 2024-08-22
// finance update on 2024-08-26
// finance update on 2024-10-21
// finance update on 2024-02-01
