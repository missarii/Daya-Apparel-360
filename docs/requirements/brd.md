# Business Requirements Document (BRD) — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-002 |
| **Version** | 1.0 |
| **Related Docs** | [Project Charter](project-charter.md), [SRS](srs.md) |

---

## 1. Business Problem Statement

Export-oriented apparel manufacturers operate under tight delivery windows, fluctuating raw material prices, strict buyer AQL quality standards, and thin per-garment margins. When departments rely on disconnected spreadsheets or standalone tools:
- **Sales** confirms orders without real-time visibility into fabric/trim availability or sewing line capacity.
- **Purchasing** over-orders or misses material shortages due to delayed BOM calculations.
- **Warehouse** struggles to distinguish physical stock from order-reserved fabric rolls, causing line stoppages.
- **Production** lacks real-time cutting/sewing/finishing WIP visibility and cannot isolate line-level defect spikes early.
- **Finance** calculates order profitability weeks after shipment instead of comparing planned vs. actual costs continuously.

**Daya Apparel 360** solves these gaps by unifying all departments on one transactional Oracle database with integrated business workflows.

---

## 2. Reference Business Scenario: 10,000-Trouser Export Order

This benchmark scenario drives the design, seed data, and UAT acceptance of the ERP:

1. **Customer & Order Registration:** An international buyer orders **10,000 trousers** at **$7.00/garment** ($70,000 total revenue).
2. **BOM & Material Calculation:** Standard BOM per trouser:
   - Fabric: `1.5 m` (Total: `15,000 m`)
   - Buttons: `4 pcs` (Total: `40,000 pcs`)
   - Zippers: `1 pc` (Total: `10,000 pcs`)
   - Sewing Thread: `20 m` (Total: `200,000 m`)
3. **Inventory Check & Shortage Calculation:**
   - Example: Warehouse holds `12,000 m` available fabric (`Available = On-hand - Reserved`).
   - Net shortage = `15,000 - 12,000 = 3,000 m` fabric.
4. **Purchasing & Receiving:** System generates a Purchase Requisition for `3,000 m` fabric -> Purchase Order approved -> Supplier delivers -> Warehouse records Goods Receipt with batch/roll metadata.
5. **Production Planning & Execution:** Production Order created and released (blocked unless materials are available or authorized override exists) -> Materials issued -> WIP tracked across **Cutting -> Sewing -> Finishing -> Packing**.
6. **Quality & NCR:** In-line and final inspections record defects (e.g., `8 / 100 = 8%` defect rate threshold trigger) -> NCR & CAPA created for root-cause resolution -> Final lot approved.
7. **Export & Logistics:** Cartons packed, packing list generated, container/shipment booked, export documents produced, shipment dispatched.
8. **Finance & Profitability:** Actual costs captured:
   - Fabric: `$25,000`
   - Accessories: `$5,000`
   - Labor: `$12,000`
   - Manufacturing Overhead: `$4,000`
   - Packing & Export: `$3,000`
   - **Total Production Cost:** `$49,000` (`$4.90 / garment`)
   - **Sales Revenue:** `$70,000` (`$7.00 / garment`)
   - **Gross Profit:** `$21,000` (**30.0% Gross Margin**)
9. **Executive Reporting:** Dashboard updates open orders, production achievement %, defect rate %, and on-time delivery % directly from live database transactions.

---

## 3. Business Requirements Summary

| ID | Business Area | Requirement Description | Business Value |
| --- | --- | --- | --- |
| **BR-01** | Sales & CRM | Centralize buyer profiles, quotations, and sales order lifecycle with active-customer checks | Eliminates unapproved or duplicate orders |
| **BR-02** | MRP & Purchasing | Automatically explode BOMs on order confirmation and raise requisitions for net shortages | Prevents material stockouts and rush air-freight |
| **BR-03** | Inventory Control | Track `On-hand`, `Reserved`, and `Available` stock via an immutable movement ledger | Guarantees real-time stock accuracy across orders |
| **BR-04** | Manufacturing | Enforce material readiness before releasing production orders and track WIP by operation | Improves line utilization and delivery predictability |
| **BR-05** | Quality & NCR | Link defects to production line, style, stage, and inspector; enforce CAPA via NCRs | Reduces rework/rejections and protects buyer compliance |
| **BR-06** | Finance & Costing | Capture planned vs. actual fabric, trim, labor, overhead, and export costs per order | Enables real-time margin visibility per export order |
| **BR-07** | Project & Maintenance | Track major order milestones and preventive maintenance by machine operating hours | Prevents unexpected sewing/cutting machine downtime |
| **BR-08** | Export & Support | Manage packing lists, cartons, shipments, and post-go-live support/change requests | Streamlines export dispatch and continuous ERP governance |

---

## 4. Key Performance Indicators (KPIs)

- **Open Orders Count:** Total sales orders in `CONFIRMED` or `IN_PRODUCTION` status.
- **Production Target Achievement (%):** `(Actual Completed Qty / Planned Qty) * 100` across active lines.
- **Quality Defect Rate (%):** `(Total Defective Garments / Total Inspected Garments) * 100`.
- **On-Time Delivery Rate (%):** `(Orders Shipped <= Required Delivery Date / Total Shipped Orders) * 100`.
- **Order Gross Margin (%):** `((Order Revenue - Total Actual Cost) / Order Revenue) * 100`.
- docs update on 2023-01-10
- docs update on 2023-03-24
- docs update on 2023-05-11
- docs update on 2023-08-10
- docs update on 2024-05-16
- docs update on 2022-11-08
- docs update on 2022-11-15
- docs update on 2022-11-17
- docs update on 2023-04-20
- docs update on 2023-08-04
- docs update on 2023-12-08
- docs update on 2024-03-08
- docs update on 2024-06-06
