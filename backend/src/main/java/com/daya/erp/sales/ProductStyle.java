package com.daya.erp.sales;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "product_styles")
public class ProductStyle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String styleCode;
    @Column(nullable = false)
    private String styleName;
    private String category;
    private BigDecimal standardSam;
    private BigDecimal targetFobPrice;

    public ProductStyle() {}
    public ProductStyle(String styleCode, String styleName, String category, BigDecimal standardSam, BigDecimal targetFobPrice) {
        this.styleCode = styleCode;
        this.styleName = styleName;
        this.category = category;
        this.standardSam = standardSam;
        this.targetFobPrice = targetFobPrice;
    }

    public Long getId() { return id; }
    public String getStyleCode() { return styleCode; }
    public String getStyleName() { return styleName; }
    public String getCategory() { return category; }
    public BigDecimal getStandardSam() { return standardSam; }
    public BigDecimal getTargetFobPrice() { return targetFobPrice; }
}
// sales update on 2023-05-08
// sales update on 2023-08-09
// sales update on 2023-10-24
// sales update on 2024-03-04
// sales update on 2024-06-20
// sales update on 2023-03-23
// sales update on 2023-09-04
// sales update on 2024-02-15
// sales update on 2024-02-15
// sales update on 2024-07-03
// sales update on 2024-07-27
