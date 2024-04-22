package com.daya.erp.organization;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ErpUserRepository extends JpaRepository<ErpUser, Long> {
    Optional<ErpUser> findByUsername(String username);
}
// organization update on 2023-03-15
// organization update on 2023-04-06
// organization update on 2023-05-22
// organization update on 2023-05-23
// organization update on 2023-11-21
// organization update on 2024-04-17
// organization update on 2024-06-10
// organization update on 2024-06-24
// organization update on 2024-08-15
// organization update on 2023-03-02
// organization update on 2023-04-20
// organization update on 2023-07-07
// organization update on 2024-04-22
