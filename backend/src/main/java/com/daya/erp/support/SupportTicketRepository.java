package com.daya.erp.support;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {
    List<SupportTicket> findAllByOrderByIdDesc();
}
// support update on 2023-10-13
// support update on 2024-04-26
// support update on 2024-04-26
// support update on 2024-02-20
// support update on 2024-07-17
