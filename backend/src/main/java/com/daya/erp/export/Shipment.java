package com.daya.erp.export;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "shipments")
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String shipmentNumber;
    private Long salesOrderId;
    private Long packingListId;
    private String incoterm = "FOB Colombo";
    private String containerNumber;
    private String vesselOrFlight;
    private String destinationPort;
    private LocalDate plannedDispatchDate;
    private LocalDate actualDispatchDate;
    private Boolean onTime;
    private String status = "PLANNED"; // PLANNED, BOOKED, DISPATCHED, DELIVERED

    public Long getId() { return id; }
    public String getShipmentNumber() { return shipmentNumber; }
    public void setShipmentNumber(String shipmentNumber) { this.shipmentNumber = shipmentNumber; }
    public Long getSalesOrderId() { return salesOrderId; }
    public void setSalesOrderId(Long salesOrderId) { this.salesOrderId = salesOrderId; }
    public Long getPackingListId() { return packingListId; }
    public void setPackingListId(Long packingListId) { this.packingListId = packingListId; }
    public String getIncoterm() { return incoterm; }
    public void setIncoterm(String incoterm) { this.incoterm = incoterm; }
    public String getContainerNumber() { return containerNumber; }
    public void setContainerNumber(String containerNumber) { this.containerNumber = containerNumber; }
    public String getVesselOrFlight() { return vesselOrFlight; }
    public void setVesselOrFlight(String vesselOrFlight) { this.vesselOrFlight = vesselOrFlight; }
    public String getDestinationPort() { return destinationPort; }
    public void setDestinationPort(String destinationPort) { this.destinationPort = destinationPort; }
    public LocalDate getPlannedDispatchDate() { return plannedDispatchDate; }
    public void setPlannedDispatchDate(LocalDate plannedDispatchDate) { this.plannedDispatchDate = plannedDispatchDate; }
    public LocalDate getActualDispatchDate() { return actualDispatchDate; }
    public void setActualDispatchDate(LocalDate actualDispatchDate) { this.actualDispatchDate = actualDispatchDate; }
    public Boolean getOnTime() { return onTime; }
    public void setOnTime(Boolean onTime) { this.onTime = onTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
// export update on 2024-01-18
// export update on 2024-02-02
// export update on 2024-03-25
// export update on 2023-11-28
// export update on 2024-06-11
