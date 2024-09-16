# Software Requirements Specification (SRS) — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-003 |
| **Version** | 1.0 |
| **Standard** | IEEE 830 / ISO-IEC-IEEE 29148 style |
| **Related Docs** | [BRD](brd.md), [Functional Specification](functional-specification.md), [Database Design](../database/database-design.md), [OpenAPI Contract](../api/openapi.yaml) |

---

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification defines the verifiable functional requirements (`FR-*`), non-functional requirements (`NFR-*`), external interface requirements, and traceability matrix for **Daya Apparel 360**.

### 1.2 System Context
Daya Apparel 360 is a web-based modular monolith ERP comprising:
- **Client SPA:** React + TypeScript + Vite served via Nginx.
- **Application Server:** Java 21 + Spring Boot 3 REST API (`com.daya.erp.*`).
- **Database Tier:** Oracle Database Free (Docker) executing relational DDL, SQL analytical queries, and PL/SQL packages (`PKG_*`).
- **Supporting Infrastructure:** Redis (cache/rate-limiting), RabbitMQ (async events), MinIO (document/image object storage), Prometheus + Grafana (telemetry).

---

## 2. Functional Requirements

### 2.1 Organization & Administration (`FR-ORG`)
- **FR-ORG-01:** The system shall manage companies, branches, factories, departments, currencies, fiscal years/accounting periods, and global system settings.
- **FR-ORG-02:** The system shall enforce Role-Based Access Control (RBAC) across 8 standard roles (`ERP_ADMIN`, `SALES_MANAGER`, `PROCUREMENT_OFFICER`, `WAREHOUSE_OFFICER`, `PRODUCTION_MANAGER`, `QUALITY_INSPECTOR`, `ACCOUNTANT`, `EXECUTIVE`).
- **FR-ORG-03:** The system shall maintain configurable approval hierarchies (e.g., PO approval thresholds, material-override authorization).

### 2.2 Sales & CRM (`FR-SAL`)
- **FR-SAL-01:** Users shall register and manage international customers, contacts, billing/shipping addresses, and customer communication history.
- **FR-SAL-02:** Users shall manage garment styles (`PRODUCT_STYLES`), size scales (`PRODUCT_SIZES`), colorways (`PRODUCT_COLORS`), and buyer customer purchase orders (POs).
- **FR-SAL-03:** Users shall create quotations and convert approved quotations into `DRAFT` sales orders.
- **FR-SAL-04:** Order creation and confirmation shall validate that the customer status is `ACTIVE`, all line quantities are `> 0`, and `required_delivery_date >= order_date`.
- **FR-SAL-05:** Confirming a sales order (via `PKG_SALES_ORDER.CONFIRM_ORDER`) shall transition status from `DRAFT` to `CONFIRMED`, lock unauthorized edits, record `STATUS_HISTORY`, and publish an `OrderConfirmedEvent` for material planning.
- **FR-SAL-06:** Cancelling an order shall retain full audit and status history without physical deletion.

### 2.3 Purchasing & SCM (`FR-PUR`)
- **FR-PUR-01:** Upon order confirmation or MRP execution, the system shall compare BOM requirements against `Available` inventory (`On-hand - Reserved`) and create Purchase Requisitions for positive shortages.
- **FR-PUR-02:** Procurement officers shall convert approved requisitions into Purchase Orders (`DRAFT` -> `PENDING_APPROVAL` -> `APPROVED` -> `PARTIALLY_RECEIVED` -> `RECEIVED`).
- **FR-PUR-03:** The system shall track supplier quotations, lead times, and on-time/quality performance metrics.
- **FR-PUR-04:** Supplier invoice matching shall reconcile PO quantities, Goods Receipt quantities, and invoiced amounts (3-way match).

### 2.4 Warehouse & Inventory (`FR-INV`)
- **FR-INV-01:** The system shall manage multiple warehouses, storage locations/bins, material batches, and fabric roll barcodes.
- **FR-INV-02:** Every stock change (Goods Receipt, Goods Issue, Transfer Out/In, Adjustment) shall insert an immutable record in `STOCK_MOVEMENTS` and atomically update `INVENTORY_BALANCES` via `PKG_INVENTORY`.
- **FR-INV-03:** The system shall enforce `AVAILABLE_QTY = ON_HAND_QTY - RESERVED_QTY` and prevent negative available balances on standard issues/reservations.
- **FR-INV-04:** Materials required by a confirmed sales/production order shall be reserved via `STOCK_RESERVATIONS`.

### 2.5 Manufacturing & Production (`FR-MFG`)
- **FR-MFG-01:** Engineers shall define multi-component Bills of Materials (`BILLS_OF_MATERIALS`, `BOM_LINES`) with wastage allowances and standard routing steps (`ROUTINGS`).
- **FR-MFG-02:** Production planners shall create Production Orders (`PLANNED`) specifying style, planned quantity, production line, and planned start/end dates.
- **FR-MFG-03:** Releasing a Production Order (`PLANNED` -> `RELEASED`) via `PKG_PRODUCTION` shall verify material availability/reservations; if short, release shall fail with conflict (`409`) unless overridden by an authorized `PRODUCTION_MANAGER`/`ERP_ADMIN`.
- **FR-MFG-04:** Floor supervisors shall record operation progress (`CUTTING`, `SEWING`, `FINISHING`, `PACKING`), completed quantities, scrap, and WIP status (`IN_PROGRESS` -> `COMPLETED`).
- **FR-MFG-05:** The system shall compute planned vs. actual material and labor variance upon completion.

### 2.6 Quality & NCR (`FR-QUA`)
- **FR-QUA-01:** Inspectors shall record inspections at `INCOMING`, `FABRIC`, `CUTTING`, `SEWING`, and `FINAL` stages linked to order, style, line, and inspector.
- **FR-QUA-02:** Each inspection shall record sample size, inspected quantity, defective quantity, defect category, and pass/fail result (`Defect Rate = Defective / Inspected * 100`).
- **FR-QUA-03:** Failed inspections or critical defects shall create a Non-Conformance Report (`NCR_RECORDS`) capturing root cause, corrective action, preventive action, and closure sign-off via `PKG_QUALITY`.

### 2.7 Finance & Costing (`FR-FIN`)
- **FR-FIN-01:** Accountants shall manage a Chart of Accounts (`ACCOUNTS`), Cost Centers, Budgets, General Ledger postings, Customer Invoices (AR), Supplier Invoices (AP), and Payments.
- **FR-FIN-02:** `PKG_FINANCE` shall calculate planned and actual order costs across 6 buckets: Fabric, Accessories, Direct Labor, Manufacturing Overhead, Packaging, and Export Logistics.
- **FR-FIN-03:** The system shall compute `Cost per Garment`, `Total Order Cost`, `Revenue`, `Gross Profit`, and `Gross Margin %`.
- **FR-FIN-04:** Financial postings shall balance debits and credits before committing ledger entries.

### 2.8 Project Management & Maintenance (`FR-PRJ`, `FR-MNT`)
- **FR-PRJ-01:** Large export orders shall support project records with milestones (`Order Confirmation`, `Material Procurement`, `Production Start`, `Production Completion`, `Final Inspection`, `Shipment`), tasks, resource allocation, budgets, costs, and milestone/project reports.
- **FR-MNT-01:** Maintenance teams shall register machinery assets (`ASSETS`) with machine identification, operating hour counters, and preventive schedules (e.g., every 500 hours).
- **FR-MNT-02:** Reaching a preventive threshold or logging a breakdown ticket shall generate a Maintenance Work Order (`MAINTENANCE_ORDERS`) tracking spare parts inventory, downtime hours, and maintenance costs.

### 2.9 Export & Logistics (`FR-EXP`)
- **FR-EXP-01:** Logistics officers shall plan shipments, generate packing lists, manage cartons and containers, and book/track shipments (`SHIPMENTS`, `SHIPMENT_LINES`, `PACKING_LISTS`).
- **FR-EXP-02:** Dispatching a shipment shall record export document references (Commercial Invoice, Packing List, Bill of Lading/AWB metadata in MinIO) and delivery confirmation, updating order delivery status via `PKG_EXPORT`. (Live customs gateway EDI integrations are treated as separate integration work.)

### 2.10 Reporting, Integrations & ERP Support (`FR-RPT`, `FR-INT`, `FR-SUP`)
- **FR-RPT-01:** Executive and operational dashboards shall compute real-time KPIs from Oracle views and `PKG_REPORTING`, with optional Metabase BI analytics.
- **FR-INT-01:** Asynchronous events (PO approvals, material shortage alerts, production delays, shipment updates, invoice reminders, ticket assignments, large report exports) shall be dispatched via RabbitMQ email/PDF workers.
- **FR-INT-02:** Barcode labels shall be supported for fabric rolls, material batches, cartons, and finished goods; documents and inspection photos shall be stored in S3/MinIO object storage with metadata in Oracle.
- **FR-SUP-01:** End users shall submit support tickets (`SUPPORT_TICKETS`), change requests (`CHANGE_REQUESTS`), and view release records (`RELEASE_RECORDS`), user training records, backup/recovery logs, and UAT results.
- **FR-ADV-01 (Post-Core Enhancements):** Optional AI demand/delay forecasting and automated workflow approvals shall augment planning without replacing deterministic ERP rules for stock movements, financial postings, or production approvals.

---

## 3. Non-Functional Requirements

| ID | Category | Requirement | Target Metric |
| --- | --- | --- | --- |
| **NFR-01** | Performance | Standard OLTP API response time (p95) | `< 300 ms` under 100 concurrent users |
| **NFR-02** | Performance | Executive reporting / analytical queries via views/PL-SQL | `< 2.0 s` |
| **NFR-03** | Reliability | ACID transaction consistency across Java services & PL/SQL | Zero orphan movements or partial order updates |
| **NFR-04** | Security | Password hashing (BCrypt/Argon2), TLS 1.2+, RBAC on all endpoints | 100% authenticated & authorized API access |
| **NFR-05** | Auditability | Immutable `AUDIT_LOGS` & `STATUS_HISTORY` for all state transitions | 100% traceability (`created_by`, `updated_by`, timestamp) |
| **NFR-06** | Maintainability | Strict Spring Boot module boundaries & Flyway versioned DDL | Zero circular module dependencies |
| **NFR-07** | Portability | Containerized deployment via Docker Compose / Linux | Reproducible local/staging setup in `< 10 min` |
| **NFR-08** | Observability | Prometheus metrics, structured JSON logs, health endpoints | `/actuator/health` & Grafana dashboards active |

---

## 4. Requirements Traceability Matrix (Core Slice)

| Requirement | Domain Module | Oracle Table(s) | PL/SQL Package | REST Endpoint Group |
| --- | --- | --- | --- | --- |
| FR-SAL-04..06 | `sales` | `SALES_ORDERS`, `SALES_ORDER_LINES`, `STATUS_HISTORY` | `PKG_SALES_ORDER` | `/api/v1/sales-orders` |
| FR-PUR-01..04 | `purchasing` | `PURCHASE_REQUISITIONS`, `PURCHASE_ORDERS`, `PURCHASE_ORDER_LINES` | `PKG_PURCHASING` | `/api/v1/purchase-orders` |
| FR-INV-01..04 | `inventory` | `INVENTORY_BALANCES`, `STOCK_MOVEMENTS`, `STOCK_RESERVATIONS` | `PKG_INVENTORY` | `/api/v1/inventory`, `/api/v1/goods-receipts` |
| FR-MFG-01..05 | `manufacturing` | `BILLS_OF_MATERIALS`, `PRODUCTION_ORDERS`, `PRODUCTION_OPERATIONS` | `PKG_PRODUCTION` | `/api/v1/production-orders` |
| FR-QUA-01..03 | `quality` | `QUALITY_INSPECTIONS`, `QUALITY_DEFECTS`, `NCR_RECORDS` | `PKG_QUALITY` | `/api/v1/quality-inspections`, `/api/v1/ncr` |
| FR-FIN-01..04 | `finance` | `ACCOUNTS`, `INVOICES`, `INVOICE_LINES`, `PAYMENTS`, `ORDER_COSTINGS` | `PKG_FINANCE` | `/api/v1/invoices` |
| FR-EXP-01..02 | `export` | `SHIPMENTS`, `SHIPMENT_LINES`, `PACKING_LISTS` | `PKG_EXPORT` | `/api/v1/shipments` |
| FR-RPT-01 | `reporting` | Views `V_EXECUTIVE_KPIS`, `V_ORDER_PROFITABILITY`, etc. | `PKG_REPORTING` | `/api/v1/reports` |
