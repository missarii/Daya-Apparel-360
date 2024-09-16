# Technical Architecture — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-005 |
| **Version** | 1.0 |
| **Pattern** | Modular Monolith (Spring Boot + Oracle DB + Event-Driven Workers) |
| **Related Docs** | [SRS](../requirements/srs.md), [Database Design](../database/database-design.md), [Security Design](security-design.md) |

---

## 1. Architectural Style: Modular Monolith

Daya Apparel 360 adopts a **Modular Monolith** architecture. A single deployable Spring Boot backend houses strictly bounded business modules sharing one Oracle Database instance. This avoids distributed transaction complexity across tightly coupled ERP workflows (Order -> MRP -> Inventory Reservation -> Production -> Costing) while preserving clean module interfaces for future extraction if required.

```mermaid
flowchart TB
    Users["ERP Users (Web Browser)"] --> Nginx["Nginx Reverse Proxy (HTTPS)"]
    Nginx --> React["React 18 + TypeScript + Vite SPA"]
    React -->|"REST / JSON (JWT)"| API["Spring Boot 3 Modular Monolith"]

    subgraph Backend["Spring Boot Modules (com.daya.erp.*)"]
        ORG["org & security"]
        CRM["crm & sales"]
        SCM["purchasing & inventory"]
        MFG["manufacturing & quality"]
        FIN["finance & project"]
        EXP["export & maintenance"]
        RPT["reporting & support"]
    end

    API --> Backend
    Backend -->|"JPA (CRUD) + JdbcTemplate (PL/SQL)"| Oracle[("Oracle Database Free\nSQL + PL/SQL Packages")]
    Backend -->|"Cache / Rate Limit"| Redis[("Redis")]
    Backend -->|"Async Domain Events"| Rabbit["RabbitMQ"]
    Rabbit --> Workers["Async Workers\n(MRP, Email, PDF, Alerts)"]
    Workers --> MinIO[("MinIO Object Storage")]
    Workers --> Oracle
    Backend --> Prom["Prometheus + Grafana"]
    Oracle --> Metabase["Metabase BI (Read Views)"]
```

---

## 2. Application Layers

| Layer | Package / Location | Responsibility |
| --- | --- | --- |
| **Presentation** | `frontend/src/modules/*` | React UI, dashboards, forms, client validation, RBAC route guards |
| **API** | `*.controller` | Versioned REST endpoints (`/api/v1/*`), Jakarta Bean Validation, OpenAPI annotations |
| **Application** | `*.service` | Use-case orchestration, `@Transactional` boundaries, domain event publishing |
| **Domain** | `*.entity`, `*.validation` | Core domain models, invariants, state transition validation |
| **Persistence** | `*.repository` | Spring Data JPA for CRUD; `JdbcTemplate` / `SimpleJdbcCall` for PL/SQL & analytics |
| **Database** | `database/` | Oracle tables, constraints, indexes, analytical views, `PKG_*` PL/SQL packages |
| **Infrastructure** | `common/`, `security/`, `infrastructure/` | JWT security, exception handler, Redis cache, RabbitMQ consumers, MinIO client |

---

## 3. Backend Module Boundaries (`com.daya.erp`)

```text
backend/src/main/java/com/daya/erp/
├── common/           # ApiResponse, GlobalExceptionHandler, AuditAware, BaseEntity
├── security/         # JWT filter, UserDetailsService, RBAC annotations
├── organization/     # Companies, factories, departments, users, roles, fiscal periods
├── crm/              # Customers, contacts, addresses, communication logs
├── sales/            # Product styles, quotations, sales orders
├── purchasing/       # Suppliers, purchase requisitions, purchase orders
├── inventory/        # Warehouses, locations, batches, stock movements, reservations
├── manufacturing/    # BOMs, routings, production orders, floor operations
├── quality/          # Inspections, defect logs, NCR, CAPA
├── finance/          # Chart of accounts, invoices, payments, order costings
├── project/          # Order projects, milestones, tasks
├── maintenance/      # Assets, PM schedules, maintenance work orders
├── export/           # Packing lists, cartons, shipments, export doc metadata
├── reporting/        # Executive KPIs, operational reports
└── support/          # Support tickets, change requests, release records
```

### Cross-Module Communication Rules
1. **Synchronous Reads/Commands:** Modules communicate only via public **Service interfaces** or **PL/SQL packages**—never by injecting another module's internal JPA repository directly.
2. **Asynchronous Events (Spring Events -> RabbitMQ):**
   - `SalesOrderConfirmedEvent` -> triggers MRP shortage check (`purchasing`) & project milestone update (`project`).
   - `GoodsReceiptPostedEvent` -> notifies `manufacturing` of newly available material.
   - `InspectionFailedEvent` -> triggers `NCR` alert & supervisor notification.
   - `ShipmentDispatchedEvent` -> triggers customer invoice reminder & shipment email.

---

## 4. Data Access Strategy: JPA + JDBC/PL-SQL

To showcase enterprise Oracle engineering without duplicating business logic:

| Operation Category | Mechanism | Rationale |
| --- | --- | --- |
| Master data CRUD (Customers, Suppliers, Styles, Assets) | **Spring Data JPA** | Fast development, clean paging/sorting, optimistic locking (`@Version`) |
| Complex transactional state changes & ledgers | **PL/SQL Packages via `SimpleJdbcCall`** | Atomic row locking (`SELECT ... FOR UPDATE`), ledger consistency, zero round-trips |
| Executive KPIs & multi-join operational reports | **Oracle Views + `JdbcTemplate`** | Analytical window functions (`SUM OVER`, `RANK`), execution plan tuning |

**Rule:** A business rule lives in **one** authoritative place. Inventory balance math, order confirmation locks, and costing rollups live in Oracle PL/SQL (`PKG_INVENTORY`, `PKG_SALES_ORDER`, `PKG_FINANCE`); workflow orchestration and external integrations live in Spring Boot services.

---

## 5. Infrastructure Components

- **Oracle Database Free (`gvenzl/oracle-free:23-slim` or `23-full`):** Primary OLTP and reporting database, initialized via Flyway migrations (`database/migrations/`).
- **Redis 7:** Caches read-heavy master data (`product_styles`, `chart_of_accounts`, `roles`) and enforces login rate limits.
- **RabbitMQ 3:** Durable queues (`erp.mrp.queue`, `erp.notifications.queue`, `erp.reports.queue`) with Dead Letter Queues (`*.dlq`) for reliable retries.
- **MinIO:** S3-compatible object storage for fabric inspection photos, PO PDFs, packing lists, and shipping documents; metadata (`bucket`, `object_key`, `checksum`) is stored in Oracle `DOCUMENT_ATTACHMENTS`.
- **Prometheus & Grafana:** Scrapes Spring Boot `/actuator/prometheus`, HikariCP Oracle connection pool metrics, RabbitMQ queue depth, and JVM health.
