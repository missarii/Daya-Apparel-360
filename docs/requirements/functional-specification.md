# Functional Specification — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-004 |
| **Version** | 1.0 |
| **Related Docs** | [SRS](srs.md), [API Documentation](../api/api-documentation.md), [Database Design](../database/database-design.md) |

---

## 1. Purpose

This Functional Specification translates the SRS requirements into exact module workflows, state transition machines, business validations, and domain formulas for each of the 11 functional areas.

---

## 2. Module Specifications

### 2.1 Organization & Administration
- **Hierarchy:** `Company` -> `Branch` / `Factory` -> `Department`. Every operational order belongs to a factory for capacity and costing isolation.
- **Users & Roles:** Users are assigned one or more roles; permissions resolve additively across all 8 roles (`ERP_ADMIN`, `SALES_MANAGER`, `PROCUREMENT_OFFICER`, `WAREHOUSE_OFFICER`, `PRODUCTION_MANAGER`, `QUALITY_INSPECTOR`, `ACCOUNTANT`, `EXECUTIVE`).
- **System Configuration & Currencies:** Centralized system settings, multi-currency configuration, and configurable approval hierarchies (`APPROVAL_RULES`) determine when a Purchase Order or Production Override requires manager sign-off.
- **Fiscal Years & Periods:** Financial postings are rejected if the transaction date falls in a `CLOSED` accounting period.

### 2.2 Sales & CRM
- **Customer & Style Management:** Registration of international customers, contacts, addresses, communication history, garment styles, and customer purchase order references.
- **State Machine (`SALES_ORDERS.STATUS`):**
  - `DRAFT` -> `CONFIRMED` -> `IN_PRODUCTION` -> `COMPLETED`
  - `DRAFT` or `CONFIRMED` -> `CANCELLED` (requires cancellation reason; retains audit history and releases any unconsumed reservations).
- **Business Rules:**
  1. Customer `STATUS` must equal `ACTIVE`.
  2. Each `SALES_ORDER_LINES.QUANTITY > 0` and `UNIT_PRICE >= 0`.
  3. `LINE_TOTAL = ROUND(QUANTITY * UNIT_PRICE, 2)`; `TOTAL_AMOUNT = SUM(LINE_TOTAL)`.
  4. `REQUIRED_DELIVERY_DATE` must be valid (`>= ORDER_DATE`).
  5. Confirmed orders cannot have lines modified directly without authorization; changes require an authorized amendment or cancellation.

### 2.3 Purchasing & SCM
- **MRP Shortage Calculation:**
  $$\text{Gross Requirement} = \sum (\text{Order Qty} \times \text{BOM Qty Per Unit} \times (1 + \text{Wastage \%}))$$
  $$\text{Net Shortage} = \max(0,\; \text{Gross Requirement} - \text{Available Inventory})$$
- **Purchase Order State Machine:**
  - `DRAFT` -> `PENDING_APPROVAL` -> `APPROVED` -> `PARTIALLY_RECEIVED` -> `RECEIVED` (or `CANCELLED` prior to receipt).
- **Goods Receipt Integration:** Posting a Goods Receipt creates `+QTY` ledger entries in `STOCK_MOVEMENTS`, creates `MATERIAL_BATCHES` records, and increments `PURCHASE_ORDER_LINES.RECEIVED_QTY`.

### 2.4 Warehouse & Inventory
- **Stock Availability Formula:**
  $$\text{Available Qty} = \text{On-hand Qty} - \text{Reserved Qty}$$
- **Ledger Rules:**
  - Direct SQL updates to `INVENTORY_BALANCES` from application controllers are prohibited; all changes flow through `PKG_INVENTORY`.
  - Supported `MOVEMENT_TYPE` values: `GOODS_RECEIPT` (`+`), `MATERIAL_ISSUE` (`-`), `TRANSFER_OUT` (`-`), `TRANSFER_IN` (`+`), `ADJUSTMENT_IN` (`+`), `ADJUSTMENT_OUT` (`-`), `PRODUCTION_RECEIPT` (`+`).
  - **Reservation Lifecycle:** `ACTIVE` -> `CONSUMED` (on issue) or `RELEASED` (on cancellation).
  - **Valuation:** Weighted Average Cost (WAC) updated on each positive receipt:
    $$\text{New Unit Cost} = \frac{(\text{Old Qty} \times \text{Old Cost}) + (\text{Receipt Qty} \times \text{Receipt Unit Cost})}{\text{Old Qty} + \text{Receipt Qty}}$$

### 2.5 Manufacturing & Production
- **Production Order State Machine:**
  - `PLANNED` -> `RELEASED` -> `IN_PROGRESS` -> `COMPLETED` (or `CANCELLED` before completion).
- **Release Gate:**
  - Before `PLANNED` -> `RELEASED`, `PKG_PRODUCTION.RELEASE_ORDER` checks BOM material reservations/availability.
  - If any required material is short and `p_override_flag = 'N'`, raise `-20021` (`INSUFFICIENT_MATERIAL`).
  - Override (`p_override_flag = 'Y'`) requires `PRODUCTION_MANAGER` or `ERP_ADMIN` role and writes an entry to `AUDIT_LOGS`.
- **Operation Tracking (`PRODUCTION_OPERATIONS`):**
  - Sequential routing steps: `10: CUTTING`, `20: SEWING`, `30: FINISHING`, `40: PACKING`.
  - Tracks `PLANNED_QTY`, `COMPLETED_QTY`, `REJECTED_QTY`, `WIP_QTY = COMPLETED_PREV - COMPLETED_CURR`.

### 2.6 Quality & NCR
- **Inspection Stages:** `INCOMING`, `FABRIC`, `CUTTING`, `SEWING`, `FINAL`.
- **Defect Rate Formula:**
  $$\text{Defect Rate (\%)} = \frac{\text{Defective Qty}}{\text{Inspected Qty}} \times 100$$
- **NCR Triggering:**
  - If inspection result is `FAILED` (e.g., defect rate exceeds AQL/threshold), `PKG_QUALITY` auto-opens or links an `NCR_RECORDS` item with status `OPEN` -> `IN_INVESTIGATION` -> `CAPA_IMPLEMENTED` -> `CLOSED`.
  - Final packing/shipment of a production batch requires a `PASSED` `FINAL` inspection.

### 2.7 Finance & Costing
- **Garment Cost Rollup (`ORDER_COSTINGS`):**
  $$\text{Total Cost} = \text{Fabric} + \text{Accessories} + \text{Labor} + \text{Overhead} + \text{Packaging} + \text{Export}$$
  $$\text{Cost per Garment} = \frac{\text{Total Cost}}{\text{Good Produced Qty}}$$
  $$\text{Gross Profit} = \text{Sales Revenue} - \text{Total Cost}, \quad \text{Gross Margin (\%)} = \frac{\text{Gross Profit}}{\text{Sales Revenue}} \times 100$$
- **Invoicing (`INVOICES`):**
  - Types: `CUSTOMER_AR`, `SUPPLIER_AP`.
  - Statuses: `DRAFT` -> `POSTED` -> `PARTIALLY_PAID` -> `PAID` (or `VOID`).
  - Recording a payment updates `PAID_AMOUNT` and marks invoice `PAID` when `PAID_AMOUNT >= TOTAL_AMOUNT`.

### 2.8 Project Management
- Each major sales order can instantiate a `PROJECTS` record with 6 standardized `PROJECT_MILESTONES`:
  1. Order Confirmation
  2. Material Procurement
  3. Production Start
  4. Production Completion
  5. Final Inspection
  6. Shipment
- Milestone status updates automatically or via Project Manager review (`PENDING` -> `IN_PROGRESS` -> `COMPLETED` / `DELAYED`).

### 2.9 Service & Maintenance
- **Asset Preventive Rule:** Each machine in `ASSETS` tracks `CURRENT_OPERATING_HOURS` and `PM_INTERVAL_HOURS` (e.g., `500` hrs).
- When `CURRENT_OPERATING_HOURS >= NEXT_PM_HOURS`, a scheduled job or trigger flags `PM_DUE` and generates a `PREVENTIVE` work order in `MAINTENANCE_ORDERS`.
- Breakdowns generate `BREAKDOWN` work orders capturing `DOWNTIME_HOURS`, `SPARE_PARTS_COST`, and `LABOR_COST`.

### 2.10 Export & Logistics
- **Packing Lists & Cartons:** `PACKING_LISTS` groups finished garments by style/size/color into numbered cartons (`CARTON_COUNT`, `GROSS_WEIGHT_KG`, `NET_WEIGHT_KG`, `CBM`).
- **Shipment State Machine (`SHIPMENTS.STATUS`):**
  - `PLANNED` -> `BOOKED` -> `DISPATCHED` -> `DELIVERED`.
- Dispatching a shipment deducts finished goods inventory (`GOODS_ISSUE` / `SHIPMENT_DISPATCH`), updates linked sales order status to `COMPLETED` once full order quantity is shipped, and enables on-time delivery KPI tracking (`ACTUAL_DISPATCH_DATE <= REQUIRED_DELIVERY_DATE`).

### 2.11 ERP Implementation, Support & Governance
- **Support Tickets (`SUPPORT_TICKETS`):** `OPEN` -> `TRIAGED` -> `IN_PROGRESS` -> `UAT` -> `RESOLVED` -> `CLOSED` (supporting issue prioritization and full resolution workflow).
- **Change Requests (`CHANGE_REQUESTS`) & Releases (`RELEASE_RECORDS`):** Tracks functional/schema changes, UAT test cases and results, deployment history, release notes, user training, system configuration, data migration, and backup & recovery records.
