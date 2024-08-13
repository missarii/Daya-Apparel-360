package com.daya.erp.organization;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SystemSettingRepository extends JpaRepository<SystemSetting, Long> {
    Optional<SystemSetting> findBySettingKey(String settingKey);
}
// organization update on 2023-05-08
// organization update on 2023-07-18
// organization update on 2024-03-15
// organization update on 2024-03-26
// organization update on 2024-05-22
// organization update on 2024-05-23
// organization update on 2023-03-07
// organization update on 2023-03-08
// organization update on 2023-06-26
// organization update on 2023-09-18
// organization update on 2023-10-03
// organization update on 2023-10-25
// organization update on 2024-01-02
// organization update on 2024-02-26
// organization update on 2024-06-11
// organization update on 2024-06-18
// organization update on 2024-08-13
