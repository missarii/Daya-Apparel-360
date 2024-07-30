package com.daya.erp.inventory;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "items")
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String itemCode;
    @Column(nullable = false)
    private String itemName;
    private String itemType;
    private String uom;
    private BigDecimal standardCost;
    private BigDecimal reorderLevel;

    public Item() {}
    public Item(String itemCode, String itemName, String itemType, String uom, BigDecimal standardCost, BigDecimal reorderLevel) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.itemType = itemType;
        this.uom = uom;
        this.standardCost = standardCost;
        this.reorderLevel = reorderLevel;
    }

    public Long getId() { return id; }
    public String getItemCode() { return itemCode; }
    public String getItemName() { return itemName; }
    public String getItemType() { return itemType; }
    public String getUom() { return uom; }
    public BigDecimal getStandardCost() { return standardCost; }
    public BigDecimal getReorderLevel() { return reorderLevel; }
}
// inventory update on 2023-07-12
// inventory update on 2023-12-19
// inventory update on 2024-01-14
// inventory update on 2024-02-06
// inventory update on 2024-02-07
// inventory update on 2024-04-11
// inventory update on 2024-07-22
// inventory update on 2023-03-31
// inventory update on 2023-05-24
// inventory update on 2023-10-12
// inventory update on 2023-11-16
// inventory update on 2023-12-05
// inventory update on 2023-12-11
// inventory update on 2024-03-12
// inventory update on 2024-03-18
// inventory update on 2024-03-22
// inventory update on 2024-04-25
// inventory update on 2024-06-10
// inventory update on 2024-07-30
