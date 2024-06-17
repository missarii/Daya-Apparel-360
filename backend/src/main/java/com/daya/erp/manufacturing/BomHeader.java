package com.daya.erp.manufacturing;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bills_of_materials")
public class BomHeader {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productStyleId;
    private String bomVersion = "V1.0";
    private boolean active = true;

    @OneToMany(mappedBy = "bom", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<BomLine> lines = new ArrayList<BomLine>();

    public Long getId() { return id; }
    public Long getProductStyleId() { return productStyleId; }
    public void setProductStyleId(Long productStyleId) { this.productStyleId = productStyleId; }
    public String getBomVersion() { return bomVersion; }
    public void setBomVersion(String bomVersion) { this.bomVersion = bomVersion; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<BomLine> getLines() { return lines; }
}
// manufacturing update on 2024-03-18
// manufacturing update on 2024-06-29
// manufacturing update on 2024-08-07
// manufacturing update on 2024-09-30
// manufacturing update on 2024-10-16
// manufacturing update on 2023-11-02
// manufacturing update on 2024-01-22
// manufacturing update on 2024-02-14
// manufacturing update on 2024-06-17
// manufacturing update on 2024-06-17
