package com.daya.erp.export;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PackingListRepository extends JpaRepository<PackingList, Long> {
    List<PackingList> findAllByOrderByIdDesc();
}
// export update on 2024-01-11
// export update on 2024-04-15
// export update on 2024-05-23
// export update on 2024-08-30
// export update on 2024-09-28
