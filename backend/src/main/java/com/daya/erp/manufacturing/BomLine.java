package com.daya.erp.manufacturing;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "bom_lines")
public class BomLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bom_id", nullable = false)
    private BomHeader bom;

    private Long itemId;
    private BigDecimal qtyPerGarment;
    private BigDecimal wastagePct = BigDecimal.ZERO;

    public BomLine() {}
    public BomLine(BomHeader bom, Long itemId, BigDecimal qtyPerGarment, BigDecimal wastagePct) {
        this.bom = bom;
        this.itemId = itemId;
        this.qtyPerGarment = qtyPerGarment;
        this.wastagePct = wastagePct;
    }

    public Long getId() { return id; }
    public Long getItemId() { return itemId; }
    public BigDecimal getQtyPerGarment() { return qtyPerGarment; }
    public BigDecimal getWastagePct() { return wastagePct; }
}
// manufacturing update on 2023-09-05
// manufacturing update on 2023-12-22
// manufacturing update on 2024-09-26
// manufacturing update on 2023-08-15
// manufacturing update on 2024-02-18
// manufacturing update on 2024-07-01
// manufacturing update on 2024-08-20
// manufacturing update on 2024-08-23
