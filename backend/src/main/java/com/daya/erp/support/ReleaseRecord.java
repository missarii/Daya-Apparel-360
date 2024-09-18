package com.daya.erp.support;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "release_records")
public class ReleaseRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String version;
    private String environment;
    private String releaseNotes;
    private String status = "DEPLOYED";
    private LocalDate releasedDate = LocalDate.now();

    public ReleaseRecord() {}
    public ReleaseRecord(String version, String environment, String releaseNotes, String status) {
        this.version = version;
        this.environment = environment;
        this.releaseNotes = releaseNotes;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getVersion() { return version; }
    public String getEnvironment() { return environment; }
    public String getReleaseNotes() { return releaseNotes; }
    public String getStatus() { return status; }
    public LocalDate getReleasedDate() { return releasedDate; }
}
// support update on 2023-11-21
// support update on 2024-04-11
// support update on 2024-05-28
// support update on 2024-09-09
// support update on 2023-12-15
// support update on 2024-01-17
// support update on 2024-05-17
// support update on 2024-09-18
