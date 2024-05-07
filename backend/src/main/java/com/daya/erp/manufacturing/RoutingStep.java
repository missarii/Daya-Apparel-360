package com.daya.erp.manufacturing;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "routings")
public class RoutingStep {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productStyleId;
    private Integer sequenceNo;
    private String operationCode;
    private String operationName;
    private BigDecimal stdMinutesPerPc;

    public RoutingStep() {}
    public RoutingStep(Long productStyleId, Integer sequenceNo, String operationCode, String operationName, BigDecimal stdMinutesPerPc) {
        this.productStyleId = productStyleId;
        this.sequenceNo = sequenceNo;
        this.operationCode = operationCode;
        this.operationName = operationName;
        this.stdMinutesPerPc = stdMinutesPerPc;
    }

    public Long getId() { return id; }
    public Long getProductStyleId() { return productStyleId; }
    public Integer getSequenceNo() { return sequenceNo; }
    public String getOperationCode() { return operationCode; }
    public String getOperationName() { return operationName; }
    public BigDecimal getStdMinutesPerPc() { return stdMinutesPerPc; }
}
// manufacturing update on 2024-05-23
// manufacturing update on 2024-09-13
// manufacturing update on 2024-01-30
// manufacturing update on 2024-05-07
