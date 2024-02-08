package com.daya.erp.organization;

import javax.persistence.*;

@Entity
@Table(name = "system_settings")
public class SystemSetting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String settingKey;
    private String settingValue;
    private String description;

    public SystemSetting() {}
    public SystemSetting(String settingKey, String settingValue, String description) {
        this.settingKey = settingKey;
        this.settingValue = settingValue;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getSettingKey() { return settingKey; }
    public String getSettingValue() { return settingValue; }
    public void setSettingValue(String settingValue) { this.settingValue = settingValue; }
    public String getDescription() { return description; }
}
// organization update on 2023-01-09
// organization update on 2023-04-14
// organization update on 2024-07-04
// organization update on 2024-08-01
// organization update on 2023-01-11
// organization update on 2023-02-08
// organization update on 2023-03-15
// organization update on 2023-03-25
// organization update on 2023-04-14
// organization update on 2023-11-01
// organization update on 2024-02-08
