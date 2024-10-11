# Daya Apparel 360 — Complete ERP Project Documentation

**Enterprise Apparel Manufacturing & Export Management System**

This documentation defines how to design, develop, test, deploy, and maintain the updated **Daya Apparel 360** enterprise ERP platform for **Daya Apparel Export (Pvt) Ltd**, led by the ERP Team Leader.

The system unifies every operational department of the garment manufacturing and export business onto one shared Oracle Database and integrated business workflow platform, covering:

- Enterprise software architecture (Modular Monolith)
- End-to-end apparel ERP business processes (Order-to-Export)
- Oracle SQL and PL/SQL engineering
- Sales, CRM, and Supply Chain Management (SCM)
- Manufacturing and production planning
- Quality management and Non-Conformance Reports (NCR / CAPA)
- Finance, general ledger, and garment costing
- Project management
- Service and machinery maintenance
- Export and logistics management
- Executive and operational ERP reporting
- Implementation, data migration, UAT, and go-live governance
- DevOps, observability, and production operations

> **Repository Status:** The complete **16-document Engineering Blueprint** ([docs/](docs/README.md)) and the **Oracle Database SQL & PL/SQL Foundation** ([database/](database/README.md) — `V1`–`V6` migrations, reporting views, benchmark seed data, and 8 `PKG_*` packages) are implemented in this repository. Application modules (`frontend/`, `backend/`, `infrastructure/`) follow the phased roadmap in Section 14.

---

## Table of Contents

- [1. Project Overview](#1-project-overview)
- [2. System Architecture](#2-system-architecture)
- [3. Technology Stack and Full Explanations](#3-technology-stack-and-full-explanations)
- [4. Functional Modules](#4-functional-modules)
- [5. Database Design](#5-database-design)
- [6. Backend Design Using Spring Boot](#6-backend-design-using-spring-boot)
- [7. REST API Documentation](#7-rest-api-documentation)
- [8. Complete End-to-End Business Process](#8-complete-end-to-end-business-process)
- [9. Authentication and Security](#9-authentication-and-security)
- [10. ERP Reporting and Business Intelligence](#10-erp-reporting-and-business-intelligence)
- [11. Integration and Automation](#11-integration-and-automation)
- [12. DevOps and Deployment Architecture](#12-devops-and-deployment-architecture)
- [13. Testing Strategy](#13-testing-strategy)
- [14. Implementation Roadmap](#14-implementation-roadmap)
- [15. Repository Structure](#15-repository-structure)
- [16. Complete Documentation Suite (`docs/`)](#16-complete-documentation-suite-docs)
- [17. Advanced Features to Add After the Core ERP](#17-advanced-features-to-add-after-the-core-erp)
- [18. Enterprise Capability Coverage & Delivery Scope](#18-enterprise-capability-coverage--delivery-scope)

---

## 1. Project Overview

### 1.1 Project Objective

Develop and operate a centralized ERP application for **Daya Apparel Export (Pvt) Ltd** that manages the complete operational lifecycle of garment manufacturing and international export.

The system connects all company departments through a common Oracle database and integrated business workflows, eliminating fragmented spreadsheets and manual handoffs.

### 1.2 Core Business Scenario

A foreign customer orders **10,000 trousers** from the company. The ERP handles the entire lifecycle end-to-end:

1. Register the customer and its requirements.
2. Create and confirm a sales order.
3. Calculate the required fabric and accessories (BOM explosion / MRP).
4. Check available inventory (`On-hand - Reserved`).
5. Purchase missing materials via purchase requisitions and purchase orders.
6. Receive materials into the warehouse with batch and roll traceability.
7. Create a production plan and production order.
8. Issue materials to production.
9. Track cutting, sewing, finishing, and packing operations.
10. Inspect product quality and raise NCR/CAPA for defects.
11. Pack the finished garments into cartons and build packing lists.
12. Generate export and shipment documentation.
13. Create invoices, record payments, and calculate planned vs. actual costs.
14. Show real-time order profitability and on-time delivery performance.

Every transaction updates the relevant ERP modules atomically—no department maintains a disconnected shadow application.

---

## 2. System Architecture

### 2.1 Recommended Architecture: Modular Monolith

**Daya Apparel 360** uses a **Modular Monolith** rather than splitting immediately into dozens of microservices.

A modular monolith is a single backend application divided into strictly bounded business modules. It is easier to develop, test, debug, and deploy while supporting full enterprise architecture and transactional consistency.

```text
                         USERS
                           |
               React + TypeScript UI
                           |
                    HTTPS / REST API
                           |
               Spring Boot Backend
                           |
       -----------------------------------------
       |          |           |                |
      CRM &      SCM &    Manufacturing    Finance,
      Sales    Inventory   & Quality     Export & Ops
       |          |           |                |
       -----------------------------------------
                           |
                  Business Services
                           |
                 Oracle SQL / PL/SQL
                           |
                    Oracle Database
                           |
        ---------------------------------------
        |             |                       |
    Reporting     Audit Logs            Integrations
   (Metabase)   (Status History)     (RabbitMQ / MinIO)
```

### 2.2 Application Layers

| Layer | Responsibility |
| --- | --- |
| **Presentation** | User interface, role-based views, and operational/executive dashboards |
| **API** | HTTP endpoints (`/api/v1/*`), request DTO validation, and response envelopes |
| **Application** | Use cases, `@Transactional` boundaries, and domain event orchestration |
| **Domain** | Business rules, state machines, and core ERP entities |
| **Persistence** | Database access via Spring Data JPA (CRUD) and JDBC/PL-SQL calls |
| **Database** | Oracle tables, constraints, indexes, analytical views, packages, and procedures |
| **Infrastructure** | Logging, Spring Security, Redis caching, RabbitMQ messaging, MinIO storage, and deployment |

### 2.3 Why Modular Monolith?

For this enterprise ERP rollout, a modular monolith provides:

- One unified deployment process
- Easier end-to-end debugging
- Strong ACID database transaction support across Sales, Inventory, Manufacturing, and Finance
- Clear module boundaries (`com.daya.erp.*`)
- Lower infrastructure and operational complexity
- Ability to extract heavy modules or background workers into separate services later

Asynchronous integration patterns (RabbitMQ background workers for notifications, MRP alerts, and heavy PDF/report exports) complement the core monolith without overcomplicating synchronous ERP transactions.

---

## 3. Technology Stack and Full Explanations

| Layer | Technology |
| --- | --- |
| **Frontend** | React 18+ + TypeScript + Vite |
| **Backend** | Java 21 + Spring Boot 3 |
| **Database** | Oracle Database + Oracle SQL + PL/SQL |
| **Cache & Messaging** | Redis + RabbitMQ |
| **Object Storage & BI** | MinIO (S3-compatible) + Metabase |
| **Infrastructure** | Docker + Linux + Nginx |
| **CI/CD & Observability** | GitHub Actions + Prometheus + Grafana |
| **Testing** | JUnit 5 + Mockito + Spring Boot Test + Testcontainers + Playwright |

### 3.1 React

React builds interactive, component-based departmental interfaces in Daya Apparel 360:

- Executive and operational dashboard screens
- Customer management pages
- Sales order and quotation forms
- Warehouse inventory and batch tables
- Production floor tracking screens
- Quality inspection and NCR forms
- Finance, costing, and export screens

```text
ERP Application
 ├── Sidebar
 ├── Header
 ├── Dashboard
 │    ├── KPI Card
 │    ├── Production Chart
 │    └── Order Table
 └── Sales Order Page
      ├── Customer Selector
      ├── Order Items
      └── Submit Button
```

When a user opens the Sales Order page, React requests the order data from the Spring Boot REST API and renders the screen according to the user's RBAC permissions.

### 3.2 TypeScript

TypeScript adds static type safety to JavaScript, preventing runtime bugs (such as passing a string where a numeric ID or currency amount is expected) across complex ERP objects:

```typescript
interface SalesOrder {
  id: number;
  orderNumber: string;
  customerId: number;
  totalAmount: number;
  status: "DRAFT" | "CONFIRMED" | "IN_PRODUCTION" | "COMPLETED" | "CANCELLED";
}
```

### 3.3 Vite

Vite powers the frontend build toolchain:

- Fast local development server with Hot Module Replacement (HMR)
- Instant TypeScript/JSX compilation
- Optimized production static asset bundles served via Nginx

### 3.4 Java

Java 21 is the primary backend language because it provides:

- Strong static type checking and object-oriented domain modeling
- Mature multithreading and concurrency control
- Enterprise-grade ecosystem libraries (Spring, Jackson, Flyway, Micrometer)
- Long-term maintainability for an internal company engineering team

### 3.5 Spring Boot

Spring Boot powers the modular backend application:

- Versioned REST APIs (`/api/v1/*`)
- Business service orchestration and transaction management (`@Transactional`)
- Authentication and role-based authorization (Spring Security)
- Database integration (Spring Data JPA + `JdbcTemplate` / `SimpleJdbcCall`)
- Bean validation, structured logging, metrics, and scheduled/background jobs

Example backend endpoint:

```text
POST /api/v1/sales-orders
```

Spring Boot receives the JSON request, validates the DTO, verifies the active customer and order lines, calculates totals, and persists the order into Oracle.

### 3.6 Oracle Database

Oracle Database stores all operational and financial ERP data:

- Organization, factories, users, and RBAC roles
- Customers, suppliers, and garment styles
- Sales orders, purchase requisitions, and purchase orders
- Warehouses, material batches, stock balances, and immutable movement ledgers
- Bills of Materials (BOMs), routings, and production orders
- Quality inspections and NCR/CAPA records
- Chart of accounts, invoices, payments, order costings, maintenance, shipments, and audit logs

### 3.7 Oracle SQL

Oracle SQL powers operational queries and analytical reports:

```sql
SELECT
    order_number,
    customer_id,
    order_date,
    total_amount
FROM sales_orders
WHERE status = 'CONFIRMED';
```

The database layer ([database/views/V5__reporting_views.sql](database/views/V5__reporting_views.sql)) utilizes:

- `SELECT`, `INSERT`, `UPDATE`, `DELETE`
- Multi-table `JOIN`s, `GROUP BY`, and `HAVING`
- Subqueries and Common Table Expressions (`WITH` / CTEs)
- Analytical window functions (`SUM(...) OVER`, `ROUND(...)`)
- Materialized/operational views, composite indexes, and execution plan tuning

### 3.8 PL/SQL

PL/SQL encapsulates critical, atomic transactional business logic directly inside Oracle:

- Stored procedures and functions
- Modular domain packages (`PKG_*`)
- Triggers and custom business exceptions (`RAISE_APPLICATION_ERROR`)
- Batch processing and complex reporting cursors

Example:

```sql
CREATE OR REPLACE PROCEDURE confirm_sales_order (
    p_order_id IN NUMBER
) AS
BEGIN
    UPDATE sales_orders
    SET status = 'CONFIRMED'
    WHERE order_id = p_order_id
      AND status = 'DRAFT';

    IF SQL%ROWCOUNT = 0 THEN
        RAISE_APPLICATION_ERROR(
            -20001,
            'Order cannot be confirmed'
        );
    END IF;
END;
/
```

*(In the live repository, this logic is implemented inside [database/packages/pkg_sales_order.sql](database/packages/pkg_sales_order.sql) with customer active checks, line validation, total recalculation, and `STATUS_HISTORY` / `AUDIT_LOGS` recording.)*

### 3.9 Spring Data JPA and JDBC

- **Spring Data JPA:** Used for standard CRUD operations (retrieving customers, suppliers, styles, assets, or saving master records).
- **JDBC / `JdbcTemplate` / `SimpleJdbcCall`:** Used for invoking Oracle PL/SQL packages (`PKG_*`), executing complex analytical SQL queries, and tuning performance-sensitive operational reports.

Using JPA for standard CRUD and JDBC for Oracle-specific PL/SQL and reporting gives both productivity and full database control.

### 3.10 Docker

Docker packages the entire platform into reproducible containers:

- React frontend (Nginx static build)
- Spring Boot backend
- Oracle Database Free (`gvenzl/oracle-free:23-slim`) for local development/CI/staging (with licensed Oracle Standard/Enterprise Edition for production)
- Redis
- RabbitMQ
- MinIO object storage
- Prometheus, Grafana, and Metabase

### 3.11 Redis

Redis provides:

- Caching for frequently accessed master data (garment styles, chart of accounts, roles)
- Refresh token / session state management
- Temporary workflow data
- Sliding-window login rate limiting (`429 Too Many Requests` protection)

### 3.12 Message Broker (RabbitMQ)

RabbitMQ decouples asynchronous background work from synchronous HTTP requests:

- Shipment and PO approval email notifications
- Material shortage alerts and production delay notifications
- Large PDF/Excel report generation
- Asynchronous audit and background MRP workflows

### 3.13 Reporting (Oracle SQL + Metabase)

Operational reports are served via Oracle SQL views and PL/SQL reporting packages, while **Metabase** connects to read views for interactive management analytics:

- Production efficiency
- Inventory valuation
- Order profitability
- Supplier performance
- Quality defect rates
- Shipment delays and On-Time Delivery (OTD)

### 3.14 Testing

- **JUnit 5** for Java unit testing
- **Mockito** for mocking service dependencies
- **Spring Boot Test** for API and service integration tests
- **Testcontainers (Oracle)** for database and PL/SQL package integration verification
- **Playwright** for browser end-to-end (E2E) Order-to-Export testing

### 3.15 DevOps

- **Git & GitHub** for version control and code review
- **GitHub Actions** for automated CI/CD pipelines
- **Docker** for immutable container packaging
- **Linux** for server hosting
- **Nginx** for HTTPS reverse proxy and static asset delivery
- **Prometheus & Grafana** for metrics, DB pool health, queue depth, and alerting
- **Centralized logging** for rapid production diagnostics

---

## 4. Functional Modules

Daya Apparel 360 is divided into **11 business modules** aligned to company departments. Each module owns its business entities, services, API endpoints, database tables, permissions, reports, and workflow rules while sharing the unified Oracle database.

### 4.1 Organization and Administration

**Purpose:** Configure the company structure and control secure access across the ERP.

**Functionalities:**
- Company and branch management
- Factory management
- Department management
- User management
- Role and permission management
- Approval hierarchy configuration
- Currency configuration
- Fiscal year and accounting period configuration
- Global system settings

**Standard Roles (enforced via Spring Security RBAC):**

| Role | Access Scope |
| --- | --- |
| **ERP Administrator** (`ERP_ADMIN`) | System configuration, user/role management, global settings |
| **Sales Manager** (`SALES_MANAGER`) | Customers, quotations, sales orders, CRM |
| **Procurement Officer** (`PROCUREMENT_OFFICER`) | Suppliers, purchase requisitions, purchase orders |
| **Warehouse Officer** (`WAREHOUSE_OFFICER`) | Warehouses, stock movements, goods receipt/issue, shipments |
| **Production Manager** (`PRODUCTION_MANAGER`) | BOMs, routings, manufacturing orders, WIP, maintenance |
| **Quality Inspector** (`QUALITY_INSPECTOR`) | Material, in-line, and final quality inspections, NCR/CAPA |
| **Accountant** (`ACCOUNTANT`) | Chart of accounts, AP/AR invoices, payments, GL, order costing |
| **Executive** (`EXECUTIVE`) | Management KPI dashboards, profitability, and audit reports |

### 4.2 Sales and CRM

**Purpose:** Manage international buyers, garment styles, and sales orders.

**Functionalities:**
- Customer registration
- Customer contacts
- Customer addresses (billing & shipping)
- Customer quotations
- Garment styles (`PRODUCT_STYLES`, `PRODUCT_SIZES`, `PRODUCT_COLORS`)
- Customer purchase orders (buyer PO tracking)
- Sales order creation, confirmation, and cancellation
- Order status tracking (`DRAFT` -> `CONFIRMED` -> `IN_PRODUCTION` -> `COMPLETED` / `CANCELLED`)
- Customer communication history

**Workflow:**
```text
Customer -> Quotation -> Sales Order -> Order Confirmation -> Material Planning -> Production
```

**Important Business Rules:**
- Customer must have `ACTIVE` status.
- Order line quantity must be greater than zero (`> 0`).
- Required delivery date must be valid (`>= order_date`).
- Confirmed orders cannot be edited without proper authorization.
- Cancelled orders must retain complete status and audit history (and release unconsumed reservations).

### 4.3 Purchasing and SCM

**Purpose:** Procure raw materials and manage supplier performance.

**Functionalities:**
- Supplier registration
- Supplier quotations and lead times
- Purchase requisitions (manual and MRP-generated)
- Purchase orders (`DRAFT` -> `PENDING_APPROVAL` -> `APPROVED` -> `PARTIALLY_RECEIVED` -> `RECEIVED`)
- Purchase order approvals
- Supplier delivery tracking
- Goods receipt posting
- Supplier invoice matching (3-way match: PO vs. Goods Receipt vs. Invoice)
- Supplier performance reports

**Example Shortage Workflow:**
If a production order requires `5,000 m` of fabric but only `3,000 m` is available, the ERP generates a purchase requisition for the `2,000 m` shortage:

```text
Material Requirement -> Inventory Availability -> Shortage Calculation -> Purchase Requisition -> Purchase Order -> Goods Receipt
```

### 4.4 Warehouse and Inventory

**Purpose:** Track raw materials, batches/rolls, and finished goods accurately.

**Functionalities:**
- Warehouse registration
- Warehouse locations / storage bins
- Fabric roll management
- Material batch management
- Barcode labels
- Goods receipt
- Goods issue
- Stock transfer
- Inventory adjustment
- Stock reservation
- Inventory valuation (Weighted Average Cost)
- Immutable stock movement history

**Core Inventory Formula:**
- **On-hand quantity:** Physical quantity currently recorded in the warehouse.
- **Reserved quantity:** Quantity allocated to specific sales/production orders.
- **Available quantity:**

$$\text{Available} = \text{On-hand} - \text{Reserved}$$

| Material | On-hand | Reserved | Available |
| --- | --- | --- | --- |
| Fabric A | 8,000 m | 5,000 m | 3,000 m |
| Zipper B | 12,000 | 10,000 | 2,000 |

### 4.5 Manufacturing and Production

**Purpose:** Convert raw materials into finished garments on the factory floor.

**Functionalities:**
- Product style management
- Bill of Materials (BOM) with wastage allowances
- Routing management
- Production planning (capacity, labor hours, line assignment)
- Production orders
- Material reservation
- Cutting operations
- Sewing operations
- Finishing operations
- Packing operations
- Work-in-progress (WIP) tracking
- Production completion
- Production variance analysis (planned vs. actual)

**Production Order Contents & Statuses:**
Each production order tracks order number, product style, planned quantity, production line, start/completion dates, required materials, routing steps, and status:

```text
PLANNED -> RELEASED -> IN_PROGRESS -> COMPLETED
```

### 4.6 Quality and NCR

**Purpose:** Ensure garments meet buyer AQL and compliance specifications.

**Functionalities:**
- Incoming material inspection
- Fabric inspection
- Cutting inspection
- Sewing inspection
- Final garment inspection
- Defect registration
- Quality approval
- Non-conformance report (NCR)
- Corrective action
- Preventive action
- Quality trend reports

**Defect Rate Formula:**
If `100` garments are inspected and `8` contain stitching defects:

$$\text{Defect Rate} = \frac{8}{100} \times 100 = 8\%$$

Every inspection records defect category, production line, style, stage, inspector, and corrective action so management can isolate recurring line issues immediately.

### 4.7 Finance and Costing

**Purpose:** Track financial transactions, general ledger postings, and per-order garment profitability.

**Functionalities:**
- Chart of accounts
- Accounts payable (AP)
- Accounts receivable (AR)
- Customer invoices
- Supplier invoices
- Payment records
- General ledger
- Cost center management
- Production costing (planned vs. actual)
- Budget management
- Financial reporting

**Garment Cost Calculation:**
```text
Fabric Cost
+ Accessories Cost
+ Labor Cost
+ Manufacturing Overhead
+ Packaging Cost
+ Export Cost
= Total Production Cost
```

Computes **Cost per garment**, **Total order cost**, **Sales revenue**, **Gross profit**, and **Gross profit margin (%)**.

### 4.8 Project Management

**Purpose:** Manage large customer export orders as structured projects.

**Functionalities:**
- Project creation
- Project milestones
- Task management
- Resource allocation
- Project budget
- Project costs
- Project status
- Project reports

**Standard Milestones:**
```text
Order Confirmation -> Material Procurement -> Production Start -> Production Completion -> Final Inspection -> Shipment
```

### 4.9 Service and Maintenance

**Purpose:** Maintain factory sewing, cutting, and finishing machinery to minimize unplanned downtime.

**Functionalities:**
- Asset registration
- Machine identification
- Maintenance schedules
- Preventive maintenance (PM)
- Breakdown tickets
- Maintenance work orders
- Spare parts inventory
- Maintenance costs
- Equipment downtime reports

**Example Rule:** A lockstitch sewing machine requires preventive maintenance every `500` operating hours; the ERP creates a PM alert/work order automatically when the asset reaches its maintenance threshold.

### 4.10 Export and Logistics

**Purpose:** Manage finished-goods export preparation and shipment dispatch.

**Functionalities:**
- Shipment planning
- Packing list generation
- Carton management
- Container management
- Shipment booking
- Shipment tracking
- Export documentation (Commercial Invoice, Packing List, B/L / AWB attachments)
- Delivery confirmation

*(Export document generation is handled within the ERP; live government/port customs EDI gateway integrations are scoped as separate external integration work.)*

### 4.11 ERP Implementation and Support

**Purpose:** Govern post-go-live operations, continuous improvements, and internal user support.

**Functionalities:**
- User support tickets
- Issue prioritization (P1–P4 SLA)
- Change requests
- UAT test cases and UAT results
- Deployment history and release notes
- User training records
- System configuration
- Data migration records
- Backup and recovery records

**Support Workflow:**
```text
User Reports Issue -> Support Ticket -> Issue Analysis -> Development / Configuration -> Testing -> User Acceptance -> Deployment -> Ticket Closure
```

---

## 5. Database Design

### 5.1 Database Design Principles

- Explicit `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, and `CHECK` constraints
- Oracle identity columns (`NUMBER GENERATED BY DEFAULT AS IDENTITY`)
- Composite and foreign-key indexes for OLTP and reporting performance
- ACID transactions with `SELECT ... FOR UPDATE` row locking where required
- Normalized business entities
- Standard audit columns on business tables (`created_at`, `created_by`, `updated_at`, `updated_by`) plus `STATUS_HISTORY` and `AUDIT_LOGS` for full traceability

### 5.2 Core Database Tables

| Module | Tables (`database/migrations/V1`–`V4`) |
| --- | --- |
| **Organization** | `COMPANIES`, `FACTORIES`, `DEPARTMENTS`, `USERS`, `ROLES`, `USER_ROLES`, `FISCAL_PERIODS` |
| **CRM** | `CUSTOMERS`, `CUSTOMER_CONTACTS`, `CUSTOMER_ADDRESSES` |
| **Sales** | `SALES_ORDERS`, `SALES_ORDER_LINES`, `QUOTATIONS` |
| **Products** | `PRODUCT_STYLES`, `PRODUCT_SIZES`, `PRODUCT_COLORS` |
| **Purchasing** | `ITEMS`, `SUPPLIERS`, `PURCHASE_REQUISITIONS`, `PURCHASE_ORDERS`, `PURCHASE_ORDER_LINES` |
| **Inventory** | `WAREHOUSES`, `WAREHOUSE_LOCATIONS`, `INVENTORY_BALANCES`, `STOCK_MOVEMENTS`, `MATERIAL_BATCHES`, `STOCK_RESERVATIONS` |
| **Manufacturing** | `BILLS_OF_MATERIALS`, `BOM_LINES`, `ROUTINGS`, `PRODUCTION_ORDERS`, `PRODUCTION_OPERATIONS` |
| **Quality** | `QUALITY_INSPECTIONS`, `QUALITY_DEFECTS`, `NCR_RECORDS` |
| **Finance** | `ACCOUNTS`, `INVOICES`, `INVOICE_LINES`, `PAYMENTS`, `ORDER_COSTINGS` |
| **Project** | `PROJECTS`, `PROJECT_MILESTONES` |
| **Maintenance** | `ASSETS`, `MAINTENANCE_SCHEDULES`, `MAINTENANCE_ORDERS` |
| **Export** | `SHIPMENTS`, `SHIPMENT_LINES`, `PACKING_LISTS` |
| **Support** | `SUPPORT_TICKETS`, `CHANGE_REQUESTS`, `RELEASE_RECORDS` |
| **Audit** | `AUDIT_LOGS`, `STATUS_HISTORY` |

### 5.3 Example Sales Order Schema

```sql
CREATE TABLE sales_orders (
    order_id NUMBER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    order_number VARCHAR2(30) NOT NULL UNIQUE,
    customer_id NUMBER NOT NULL,
    order_date DATE DEFAULT SYSDATE NOT NULL,
    required_delivery_date DATE NOT NULL,
    status VARCHAR2(20) DEFAULT 'DRAFT' NOT NULL,
    total_amount NUMBER(15,2) DEFAULT 0 NOT NULL,
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    created_by NUMBER NOT NULL,
    CONSTRAINT chk_sales_order_status CHECK (
        status IN ('DRAFT', 'CONFIRMED', 'IN_PRODUCTION', 'COMPLETED', 'CANCELLED')
    )
);
```

*(Full DDL with `factory_id`, `currency_code`, foreign keys, and indexes is implemented in [database/migrations/V1__core_org_crm_sales.sql](database/migrations/V1__core_org_crm_sales.sql).)*

### 5.4 Example Order Line Schema

```sql
CREATE TABLE sales_order_lines (
    order_line_id NUMBER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    order_id NUMBER NOT NULL,
    product_style_id NUMBER NOT NULL,
    quantity NUMBER(12,2) NOT NULL,
    unit_price NUMBER(15,2) NOT NULL,
    line_total NUMBER(15,2) NOT NULL,
    CONSTRAINT chk_order_line_quantity CHECK (quantity > 0),
    CONSTRAINT fk_order_line_order FOREIGN KEY (order_id) REFERENCES sales_orders(order_id)
);
```

### 5.5 Inventory Transaction Model

Never mutate inventory balances without recording why the quantity changed. Every movement appends an immutable row in `STOCK_MOVEMENTS`, while `INVENTORY_BALANCES` maintains the fast-lookup current state atomically via `PKG_INVENTORY`:

| Movement | Quantity Delta |
| --- | --- |
| Goods receipt | `+5,000` |
| Material issue | `-2,000` |
| Stock transfer out | `-500` |
| Stock transfer in | `+500` |

### 5.6 PL/SQL Domain Packages (`database/packages/`)

| Package | Responsibility | File |
| --- | --- | --- |
| `PKG_SALES_ORDER` | Create, confirm, and cancel sales orders; recalculate totals | [pkg_sales_order.sql](database/packages/pkg_sales_order.sql) |
| `PKG_INVENTORY` | Stock movements, reservations, releases, and availability checks | [pkg_inventory.sql](database/packages/pkg_inventory.sql) |
| `PKG_PURCHASING` | MRP shortage requisitions, PO approvals, and goods receipts | [pkg_purchasing.sql](database/packages/pkg_purchasing.sql) |
| `PKG_PRODUCTION` | Production order creation, material gate/override, and WIP tracking | [pkg_production.sql](database/packages/pkg_production.sql) |
| `PKG_QUALITY` | Inspections, defect rate calculation, and NCR/CAPA lifecycle | [pkg_quality.sql](database/packages/pkg_quality.sql) |
| `PKG_FINANCE` | Invoices, payments, and 6-bucket order costing/profitability | [pkg_finance.sql](database/packages/pkg_finance.sql) |
| `PKG_EXPORT` | Shipment booking, dispatch, and On-Time Delivery metrics | [pkg_export.sql](database/packages/pkg_export.sql) |
| `PKG_REPORTING` | Operational and executive reporting queries/cursors | [pkg_reporting.sql](database/packages/pkg_reporting.sql) |

A business rule lives in **one** authoritative place—Spring Boot orchestrates workflows and external integrations, while Oracle PL/SQL enforces atomic database invariants without duplicating logic unnecessarily.

See [database/README.md](database/README.md) for local Docker Oracle Database Free setup and verification commands.

---

## 6. Backend Design Using Spring Boot

### 6.1 Modular Package Structure

```text
daya-apparel-360/
└── backend/
    └── src/main/java/com/daya/erp/
        ├── common/
        │   ├── exception/
        │   ├── response/
        │   └── configuration/
        ├── security/
        ├── organization/
        ├── crm/
        ├── sales/
        ├── purchasing/
        ├── inventory/
        ├── manufacturing/
        ├── quality/
        ├── finance/
        ├── project/
        ├── maintenance/
        ├── export/
        ├── reporting/
        └── support/
```

Each business module maintains clean internal separation:

```text
sales/
├── controller/
├── service/
├── repository/
├── entity/
├── dto/
├── mapper/
└── validation/
```

### 6.2 Controller

Receives HTTP requests, validates DTO payloads, enforces RBAC (`@PreAuthorize`), and returns standard `ApiResponse` envelopes:

```java
@RestController
@RequestMapping("/api/v1/sales-orders")
public class SalesOrderController {

    private final SalesOrderService service;

    public SalesOrderController(SalesOrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody CreateSalesOrderRequest request) {
        var result = service.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
}
```

### 6.3 Service

Coordinates application use cases within `@Transactional` boundaries. For example, confirming an order:
1. Validates the order exists in `DRAFT` status.
2. Verifies customer `ACTIVE` status.
3. Validates order lines (`quantity > 0`) and delivery date.
4. Calculates/verifies order totals.
5. Invokes `PKG_SALES_ORDER.CONFIRM_ORDER`.
6. Records `STATUS_HISTORY` and `AUDIT_LOGS`.
7. Publishes an async `SalesOrderConfirmedEvent` to trigger MRP and project milestones.

### 6.4 Repository

Uses Spring Data JPA repositories for standard entity CRUD and `JdbcTemplate` / `SimpleJdbcCall` for Oracle PL/SQL packages and complex reporting views.

### 6.5 DTOs

Database entities are never exposed directly in REST responses or bound directly from HTTP requests. Dedicated request/response DTOs isolate API contracts ([docs/api/openapi.yaml](docs/api/openapi.yaml)) from internal persistence schemas.

---

## 7. REST API Documentation

### 7.1 API Naming Convention

All endpoints are versioned under `/api/v1`:

```text
/api/v1/customers
/api/v1/sales-orders
/api/v1/inventory
/api/v1/production-orders
```

### 7.2 Main API Endpoints

| Method | Endpoint | Function |
| --- | --- | --- |
| `POST` | `/api/v1/auth/login` | Authenticate user and issue JWT tokens |
| `GET` | `/api/v1/customers` | List/search customers |
| `POST` | `/api/v1/customers` | Register customer |
| `GET` | `/api/v1/customers/{id}` | Get customer details |
| `POST` | `/api/v1/sales-orders` | Create `DRAFT` sales order |
| `POST` | `/api/v1/sales-orders/{id}/confirm` | Confirm sales order & trigger MRP |
| `GET` | `/api/v1/sales-orders` | Search sales orders |
| `POST` | `/api/v1/purchase-orders` | Create purchase order |
| `POST` | `/api/v1/goods-receipts` | Receive PO materials into warehouse |
| `GET` | `/api/v1/inventory/balances` | View on-hand, reserved, and available stock |
| `POST` | `/api/v1/production-orders` | Create `PLANNED` production order |
| `POST` | `/api/v1/production-orders/{id}/release` | Release production order (material gate) |
| `POST` | `/api/v1/quality-inspections` | Record quality inspection |
| `POST` | `/api/v1/ncr` | Create NCR & CAPA record |
| `POST` | `/api/v1/invoices` | Create AR/AP invoice |
| `POST` | `/api/v1/shipments` | Create packing list & shipment |
| `GET` | `/api/v1/reports/production` | Production efficiency & variance report |

Full endpoint details, roles, and OpenAPI 3.1 schemas are in [docs/api/api-documentation.md](docs/api/api-documentation.md) and [docs/api/openapi.yaml](docs/api/openapi.yaml).

### 7.3 API Response Format

**Success Envelope:**
```json
{
  "success": true,
  "message": "Sales order created successfully",
  "data": {
    "orderNumber": "SO-2024-0001",
    "status": "DRAFT"
  }
}
```

**Error Envelope:**
```json
{
  "success": false,
  "message": "Customer is inactive",
  "errorCode": "CUSTOMER_INACTIVE"
}
```

**Standard HTTP Status Codes:** `200` OK · `201` Created · `400` Bad Request · `401` Unauthenticated · `403` Unauthorized · `404` Not Found · `409` Business Conflict · `429` Rate Limit Exceeded · `500` Unexpected Server Error.

---

## 8. Complete End-to-End Business Process

### Order-to-Export Workflow (10,000 Trousers Benchmark)

1. **Create Customer Order:** Sales creates `SO-2024-0001` for `10,000` trousers at `$7.00/garment` (`$70,000` total) and confirms it.
2. **Calculate Materials (MRP):** BOM calculates exact fabric and accessories required.
3. **Check Stock:** Inventory evaluates `Available = On-hand - Reserved` across warehouses.
4. **Purchase Shortage:** Purchasing converts auto-generated shortage requisitions into approved Purchase Orders.
5. **Receive Materials:** Warehouse receives deliveries, creates batch/roll barcode records, and posts `+QTY` stock movements.
6. **Create & Release Production Order:** Manufacturing creates Cutting, Sewing, Finishing, and Packing operations and releases the order once materials are ready.
7. **Track Production:** Supervisors record completed and rejected WIP quantities per operation.
8. **Quality Approval:** Quality Inspectors record defects, manage NCR/CAPA on failures, and approve the final lot.
9. **Pack and Ship:** Logistics builds packing lists, assigns cartons/containers, and dispatches the shipment.
10. **Invoice and Report:** Finance generates invoices, rolls up actual costs, and Management reviews live profitability and OTD KPIs.

### 8.1 Material Requirements Planning (MRP)

Standard BOM per trouser:

| Material | Quantity Per Garment | Required for 10,000 Garments |
| --- | --- | --- |
| Fabric | `1.5 meters` | `15,000 meters` |
| Buttons | `4 pcs` | `40,000 pcs` |
| Zipper | `1 pc` | `10,000 pcs` |
| Sewing Thread | `20 meters` | `200,000 meters` |

If warehouse available stock for fabric is `12,000 meters`:

$$15,000 - 12,000 = 3,000\text{ meters shortage}$$

The ERP automatically raises a Purchase Requisition for `3,000 meters` of fabric.

### 8.2 Production Planning

Production planning calculates:
- Required production quantity
- Available factory/line capacity
- Required labor hours (using style Standard Allowed Minutes / SAM)
- Planned start and completion dates
- Material availability and reservations
- Production line assignment

The release gate prevents transitioning a production order to `RELEASED` when required materials are unavailable (`409 INSUFFICIENT_MATERIAL`), unless overridden by an authorized `PRODUCTION_MANAGER` or `ERP_ADMIN` with full audit logging.

### 8.3 Quality Management

Every inspection links **Sales Order**, **Production Order**, **Product Style**, **Production Line**, **Inspection Stage**, **Inspector**, and **Defect Category**. This enables `V_QUALITY_LINE_DEFECTS` to pinpoint which sewing/cutting lines drive the highest defect rates and trigger timely CAPA.

### 8.4 Finance and Costing

Actual costs roll up from material issues, labor, overhead, and export charges:

| Cost Bucket | Amount |
| --- | --- |
| Fabric | `$25,000` |
| Accessories | `$5,000` |
| Labor | `$12,000` |
| Manufacturing Overhead | `$4,000` |
| Packing and Export | `$3,000` |
| **Total Production Cost** | **`$49,000`** |

For `10,000` trousers sold at `$7.00` per garment (`$70,000` revenue):

$$\text{Cost per garment} = \frac{49,000}{10,000} = \$4.90$$

$$\text{Gross profit} = 70,000 - 49,000 = \$21,000\quad (30.0\%\text{ Gross Margin})$$

Both **planned** and **actual** costs are stored in `ORDER_COSTINGS` for variance tracking.

---

## 9. Authentication and Security

### 9.1 Authentication (*Who are you?*)
- **Spring Security 6** stateless filter chain
- **JWT access tokens** (`15 min`) + HTTP-only refresh tokens stored/revoked in Redis
- **OAuth 2.0 / OpenID Connect** integration path with **Keycloak** for enterprise SSO

### 9.2 Authorization (*What are you allowed to do?*)
- Role-Based Access Control (**RBAC**) across all 8 roles via `@PreAuthorize` and React route guards (see full matrix in [docs/architecture/security-design.md](docs/architecture/security-design.md)).
- Example: A Warehouse Officer can receive materials (`POST /api/v1/goods-receipts`) and dispatch shipments, but cannot approve supplier payments or execute production material overrides.

### 9.3 Security Controls
- `BCryptPasswordEncoder` (cost factor `12`)—never plaintext passwords
- Role-based endpoint and UI authorization
- Strict DTO input validation (Jakarta Bean Validation)
- Parameterized JPA/JDBC queries—zero dynamic SQL concatenation (SQL injection prevention)
- HTTPS / TLS 1.2+ termination via Nginx with security headers
- Immutable `AUDIT_LOGS` and `STATUS_HISTORY`
- Token expiration & Redis sliding-window login rate limiting
- Secrets injected strictly via environment variables (never in frontend code or Git)
- Documented Oracle backup and recovery procedures

---

## 10. ERP Reporting and Business Intelligence

### 10.1 Operational Reports
- Open sales orders
- Purchase order status
- Inventory balances (`V_INVENTORY_AVAILABILITY`)
- Material shortages (`V_MATERIAL_SHORTAGES`)
- Production order status and WIP (`V_PRODUCTION_PROGRESS`)
- Production output & line efficiency
- Quality inspection results & line defect rates (`V_QUALITY_LINE_DEFECTS`)
- NCR & CAPA reports
- Shipment status & OTD
- Outstanding AR/AP invoices & Order Profitability (`V_ORDER_PROFITABILITY`)

### 10.2 Executive Dashboard

Calculated live from `V_EXECUTIVE_KPIS` and `PKG_REPORTING` (illustrative target metrics below):

| KPI | Illustrative Benchmark | Live Source |
| --- | --- | --- |
| **Open Orders** | `128` | Confirmed & In-Production `SALES_ORDERS` |
| **Production Output** | `92%` | `(Completed Qty / Planned Qty) * 100` |
| **Quality Defects** | `2.4%` | `(Defective Qty / Inspected Qty) * 100` |
| **On-Time Delivery (OTD)** | `96%` | `(On-time Dispatched Orders / Total Shipped) * 100` |

### 10.3 Reporting Architecture
Uses Oracle SQL views, PL/SQL reporting packages, Spring Boot report APIs, React dashboard charts, and optional **Metabase** BI dashboards. Heavy analytical queries run against tuned views/read models rather than locking transactional OLTP tables during peak factory shifts.

---

## 11. Integration and Automation

### 11.1 Email Integration
Triggered asynchronously for purchase order approvals, material shortage alerts, production delays, shipment updates, invoice reminders, and support ticket assignments.

### 11.2 Barcode Integration
Generates scannable barcode labels for **fabric rolls**, **material batches**, **export cartons**, and **finished goods** so warehouse operators can retrieve inventory records and post movements quickly.

### 11.3 File Storage (MinIO / S3)
Stores binary documents—PO PDFs, customer tech specifications, inspection photographs, shipment documents, and invoice attachments—in **MinIO / S3-compatible object storage**, while saving document metadata (`bucket`, `object_key`, `checksum`) in Oracle.

### 11.4 Asynchronous Processing (RabbitMQ)
```text
User confirms sales order -> ERP saves order in Oracle -> Event published to RabbitMQ -> Background worker -> Material planning (MRP) & Notifications / Reports
```
This keeps interactive user requests fast while guaranteeing reliable background execution with Dead Letter Queues (DLQs).

---

## 12. DevOps and Deployment Architecture

### 12.1 Local Development Environment (Docker Compose)

```text
Docker Compose
├── frontend (React + Vite / Nginx)
├── backend (Spring Boot 3 / Java 21)
├── oracle-db (gvenzl/oracle-free:23-slim)
├── redis
├── rabbitmq
├── minio
└── monitoring (Prometheus + Grafana)
```

### 12.2 Production Deployment Topology

```text
Internet
   |
   v
Nginx / HTTPS (TLS 1.2/1.3)
   |
   v
React Frontend
   |
   v
Spring Boot Backend
   |
   +---- Oracle Database (Licensed Production Instance)
   +---- Redis
   +---- RabbitMQ
   +---- Object Storage (MinIO / S3)
   +---- Monitoring (Prometheus, Grafana & Centralized Logs)
```

### 12.3 GitHub Actions CI/CD Workflow
1. Developer pushes code to GitHub
2. Run static code quality checks
3. Run Java unit and Oracle integration tests
4. Run frontend tests, typechecks, and production build
5. Build immutable Docker images
6. Publish images to container registry
7. Deploy to staging environment & run Flyway migrations
8. Run Playwright E2E / smoke tests
9. Approve production deployment

### 12.4 Monitoring & Observability
Prometheus and Grafana monitor backend response latency, API error rates, JVM CPU/memory, HikariCP Oracle connection pool health, database query performance, RabbitMQ queue depth/failures, and service uptime, paired with centralized application logs.

---

## 13. Testing Strategy

### 13.1 Unit Testing (JUnit 5 + Mockito)
Tests core business calculations in isolation: sales order totals, BOM/MRP material requirements, inventory availability (`On-hand - Reserved`), 6-bucket garment costing, and quality defect rate percentages.

### 13.2 Integration Testing (Spring Boot Test + Testcontainers Oracle)
Validates end-to-end persistence and cross-module interactions between Spring Boot and Oracle PL/SQL (`Sales <-> Inventory`, `Purchasing <-> Inventory`, `Manufacturing <-> Quality`, `Finance <-> Sales`).

### 13.3 End-to-End Testing (Playwright)
Simulates complete browser journeys from customer order creation through manufacturing, inspection, invoicing, and export dispatch.

### 13.4 User Acceptance Testing (UAT)
Departmental sign-off (`UAT-01` through `UAT-11` in [docs/uat/uat-plan.md](docs/uat/uat-plan.md)) verifying:
- Sales order creation & confirmation
- Automated MRP shortage calculation
- Warehouse fabric receipt & batch tracking
- Production order release gate & override controls
- Quality defect rejection & NCR/CAPA workflow
- Finance costing & invoice generation
- Export packing list & shipment completion

---

## 14. Implementation Roadmap

Build and validate in **8 structured phases**, ensuring a working, tested application at the end of every phase:

1. **Phase 1 — Foundation:** Set up Git, React, Spring Boot, Oracle, Docker, authentication (JWT/RBAC), and organization/user/role management.
2. **Phase 2 — Sales and CRM:** Implement customers, product styles, quotations, sales orders, and order confirmation.
3. **Phase 3 — Purchasing and Inventory:** Implement suppliers, MRP requisitions, purchase orders, goods receipts, stock balances, stock movements, and reservations.
4. **Phase 4 — Manufacturing:** Implement BOMs, routings, production orders, material release gates, operations, and WIP tracking.
5. **Phase 5 — Quality and Maintenance:** Implement inspections, defect tracking, NCR/CAPA, machinery assets, and 500-hour preventive maintenance work orders.
6. **Phase 6 — Finance and Export:** Implement garment costing, AP/AR invoices, payments, shipment planning, packing lists, and export dispatch.
7. **Phase 7 — Reporting and Integrations:** Implement executive KPI dashboards, PL/SQL reports, Metabase, email notifications, barcode support, MinIO document storage, and RabbitMQ workers.
8. **Phase 8 — Implementation and Operations:** Execute legacy data migration, formal UAT, user training, release management, backup/recovery drills, monitoring, and production go-live.

---

## 15. Repository Structure

```text
daya-apparel-360/
│
├── database/                         # [Implemented] Oracle DDL, Views, PL/SQL & Seed Data
│   ├── migrations/                   # Ordered Flyway-compatible SQL migrations (V1..V4)
│   ├── views/                        # Reporting & KPI views (V5)
│   ├── packages/                     # 8 core PL/SQL domain packages (PKG_*)
│   ├── seed-data/                    # 10,000-trouser Order-to-Export seed data (V6)
│   └── README.md                     # Oracle Database Free setup & verification guide
│
├── docs/                             # [Implemented] Complete 16-document ERP Blueprint
│   ├── README.md                     # Master documentation hub
│   ├── requirements/                 # Project Charter, BRD, SRS, Functional Specification
│   ├── architecture/                 # Technical Architecture & Security Design
│   ├── database/                     # Database Design, Mermaid ERD & Indexing Strategy
│   ├── api/                          # REST API Reference & OpenAPI 3.1 Specification
│   ├── implementation/               # Implementation Plan & Data Migration Plan
│   ├── uat/                          # UAT Plan & Acceptance Matrix
│   ├── deployment/                   # Deployment Guide, Support Manual & Release Mgmt
│   └── user-manual/                  # Departmental End-User Manual
│
├── frontend/                         # [Planned Phase 1+] React + TypeScript + Vite SPA
│   ├── src/
│   │   ├── components/
│   │   ├── layouts/
│   │   ├── pages/
│   │   ├── modules/
│   │   ├── services/
│   │   ├── hooks/
│   │   ├── types/
│   │   └── routes/
│   └── package.json
│
├── backend/                          # [Planned Phase 1+] Java 21 + Spring Boot 3 Backend
│   ├── src/main/java/com/daya/erp/
│   ├── src/main/resources/
│   └── pom.xml
│
├── infrastructure/                   # [Planned Phase 1+] Docker, Nginx, Prometheus/Grafana, CI/CD
│   ├── docker/
│   ├── nginx/
│   ├── monitoring/
│   └── ci-cd/
│
└── README.md                         # Master ERP Documentation (this file)
```

---

## 16. Complete Documentation Suite (`docs/`)

| Document | Purpose | Link |
| --- | --- | --- |
| **Documentation Index** | Overview and navigation across all 16 engineering documents | [docs/README.md](docs/README.md) |
| **Project Charter** | Project objectives, scope boundaries, governance, and success criteria | [docs/requirements/project-charter.md](docs/requirements/project-charter.md) |
| **Business Requirements Document** | Business problem statements, 10,000-trouser scenario, and KPIs | [docs/requirements/brd.md](docs/requirements/brd.md) |
| **Software Requirements Specification** | Formal `FR-*` / `NFR-*` requirements and traceability matrix | [docs/requirements/srs.md](docs/requirements/srs.md) |
| **Functional Specification** | Detailed module functionalities, state machines, and formulas | [docs/requirements/functional-specification.md](docs/requirements/functional-specification.md) |
| **Technical Architecture** | Modular monolith architecture, JPA/JDBC split, Redis, RabbitMQ, MinIO | [docs/architecture/technical-architecture.md](docs/architecture/technical-architecture.md) |
| **Security Design** | JWT/OIDC authentication, 8-role RBAC matrix, audit & OWASP controls | [docs/architecture/security-design.md](docs/architecture/security-design.md) |
| **Database Design** | Mermaid ERD, table catalog, ledger pattern, indexing, PL/SQL packages | [docs/database/database-design.md](docs/database/database-design.md) |
| **API Documentation** | REST conventions, JSON envelopes, error codes, and endpoint catalog | [docs/api/api-documentation.md](docs/api/api-documentation.md) |
| **OpenAPI 3.1 Contract** | Machine-readable API specification for codegen and testing | [docs/api/openapi.yaml](docs/api/openapi.yaml) |
| **Implementation Plan** | 8-phase roadmap, vertical slice strategy, and Definition of Done | [docs/implementation/implementation-plan.md](docs/implementation/implementation-plan.md) |
| **Data Migration Plan** | Legacy extraction waves, ETL validation rules, and cutover checklist | [docs/implementation/data-migration-plan.md](docs/implementation/data-migration-plan.md) |
| **UAT Plan** | End-to-end test scenarios (`UAT-01`..`UAT-11`) and sign-off rules | [docs/uat/uat-plan.md](docs/uat/uat-plan.md) |
| **Deployment Guide** | Docker Compose setup, Oracle Database config, env vars, and backups | [docs/deployment/deployment-guide.md](docs/deployment/deployment-guide.md) |
| **Support Manual** | L1/L2/L3 SLA targets, ticket workflow, and diagnostic runbooks | [docs/deployment/support-manual.md](docs/deployment/support-manual.md) |
| **Release Management** | Semantic versioning, Flyway migrations, CI/CD promotion, and rollback | [docs/deployment/release-management.md](docs/deployment/release-management.md) |
| **User Manual** | Role-based step-by-step instructions for ERP operators | [docs/user-manual/user-manual.md](docs/user-manual/user-manual.md) |

---

## 17. Advanced Features to Add After the Core ERP

Once the core Order-to-Export ERP workflow is live and stable:

- **Barcode Scanning:** Handheld/mobile scanning of fabric rolls, material batches, and export cartons in the warehouse.
- **AI Demand & Delay Forecasting:** Predictive analytics for raw material demand and production line bottlenecks. *(AI remains strictly advisory—never replacing deterministic ERP rules and audit controls for stock movements, financial postings, or production approvals.)*
- **Business Intelligence:** Advanced factory line efficiency, defect root-cause, and buyer margin analytics.
- **Workflow Automation:** Automated multi-tier approval routing and exception escalations.

---

## 18. Enterprise Capability Coverage & Delivery Scope

### 18.1 Complete Enterprise Capability Matrix

| Enterprise Area | Daya Apparel 360 Implementation |
| --- | --- |
| **Enterprise ERP Architecture** | Integrated cross-department workflows in a Spring Boot Modular Monolith |
| **Oracle SQL** | Normalized relational DDL, joins, CTEs, analytical views, indexes, execution tuning |
| **PL/SQL** | 8 domain packages (`PKG_*`), stored procedures, functions, error handling |
| **Sales & CRM** | International buyer management, styles, quotations, sales orders |
| **Supply Chain (SCM)** | MRP shortage calculation, purchasing, 3-way match, warehouse & stock ledgers |
| **Manufacturing** | Multi-component BOMs, routings, production orders, material gates, WIP tracking |
| **Project Management** | Order-level milestones, tasks, budgets, and milestone tracking |
| **Service & Maintenance** | Machinery assets, 500-hr PM schedules, breakdown work orders, downtime tracking |
| **Finance & Costing** | Chart of accounts, AP/AR, GL, 6-bucket garment costing, gross margin analysis |
| **Quality & NCR** | Stage-wise AQL inspections, defect rate analytics, NCR & CAPA workflows |
| **Implementation & Governance** | Formal SRS, ERD, OpenAPI contract, data migration, UAT, and go-live readiness |
| **System Updates & DevOps** | Docker, GitHub Actions CI/CD, Flyway release management, Prometheus/Grafana |
| **End-User Support** | SLA-backed support tickets, change requests, user manual, and runbooks |

### 18.2 Delivery Scope Decision: Vertical Slice First

Because an enterprise garment manufacturing ERP spans 11 interconnected modules, implementation prioritizes delivering a **complete, working Order-to-Export vertical slice** first before expanding auxiliary screens:

1. Customer creates and confirms a sales order.
2. ERP calculates BOM material requirements (MRP).
3. Purchasing creates and approves POs for net shortages.
4. Warehouse receives materials into batches/ledger and issues to production.
5. Production tracks Cutting, Sewing, Finishing, and Packing WIP.
6. Quality inspects garments and approves finished lots (or raises NCR/CAPA).
7. Finance calculates 6-bucket garment costs, margins, and invoices.
8. Export module records packing lists and shipment dispatch.
9. Executive dashboard displays live operational KPIs from Oracle.

Once this end-to-end vertical slice is verified in staging and UAT, the remaining supporting modules and advanced features are rolled out systematically phase by phase.

---
## Seed Data & Passwords

### Database Seed Data
The application includes seed data for immediate use. On first startup, the following default accounts are created:

### User Credentials
- **Admin**: `admin123` (role: ERP_ADMIN) — full system access
- **Sales Manager**: `sales@123` (role: SALES_MANAGER) — sales & CRM module access
- **Other users** (procurement, warehouse, production, quality, accountant, executive): `Daya@2024` — role-specific module access

### How to Use
1. Start the application: `./start-all.sh`
2. Login at `http://localhost:5173/`
3. Use the credentials above to access the system

### Included Seed Data
The database is seeded with 2022-2024 historical data including:
- Sales orders (SO-2022-0001 through SO-2024-0005) across multiple customers and styles
- Production orders with completed quantities and operation tracking
- Purchase requisitions and orders for fabric shortages
- Quality inspections with defect rates and NCR records
- Shipments with on-time delivery tracking
- Order costings with gross margin analysis
- Machine assets with preventive maintenance due dates
- Accounts and accounting structure
- Support tickets

These benchmark datasets enable immediate testing of the full Order-to-Export workflow without manual data entry.
- docs update on 2022-09-23
- docs update on 2022-09-27
- docs update on 2022-10-07
- docs update on 2022-10-20
- docs update on 2022-10-22
- docs update on 2022-10-26
- docs update on 2024-01-09
- docs update on 2024-02-10
- docs update on 2024-10-14
- docs update on 2022-09-14
- docs update on 2022-09-21
- docs update on 2022-09-22
- docs update on 2022-09-30
- docs update on 2022-11-10
- docs update on 2022-11-22
- docs update on 2022-12-26
- docs update on 2023-04-18
- docs update on 2023-06-28
- docs update on 2024-05-06
- docs update on 2024-06-26
- docs update on 2024-06-28
- docs update on 2024-10-11
