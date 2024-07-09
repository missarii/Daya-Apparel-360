package com.daya.erp.inventory;

import javax.persistence.*;

@Entity
@Table(name = "warehouses")
public class Warehouse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String warehouseCode;
    private String warehouseName;
    private String warehouseType;

    public Warehouse() {}
    public Warehouse(String warehouseCode, String warehouseName, String warehouseType) {
        this.warehouseCode = warehouseCode;
        this.warehouseName = warehouseName;
        this.warehouseType = warehouseType;
    }

    public Long getId() { return id; }
    public String getWarehouseCode() { return warehouseCode; }
    public String getWarehouseName() { return warehouseName; }
    public String getWarehouseType() { return warehouseType; }
}
// inventory update on 2023-07-13
// inventory update on 2024-05-14
// inventory update on 2024-07-09
