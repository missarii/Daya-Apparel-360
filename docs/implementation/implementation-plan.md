# Implementation Plan — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-009 |
| **Version** | 1.0 |
| **Related Docs** | [Project Charter](../requirements/project-charter.md), [SRS](../requirements/srs.md) |

---

## 1. Delivery Strategy: Vertical Slice First

Rather than building isolated UI pages across all 11 modules simultaneously, implementation follows an **8-Phase roadmap** anchored by a complete **Order-to-Export Vertical Slice** (Phases 1–6 core path) so every department workflow connects end-to-end against Oracle Database Free.

---

## 2. Phased Roadmap

| Phase | Scope | Key Deliverables | Exit Criteria |
| --- | --- | --- | --- |
| **Phase 1: Foundation** | Repo, Docker Compose, Oracle Free, Spring Boot + React scaffolds, Auth & Org | `V1` schema, JWT + RBAC (`8` roles), Company/Factory/User APIs & UI | User logs in, RBAC blocks unauthorized routes |
| **Phase 2: Sales & CRM** | Customers, product styles, quotations, sales orders | `PKG_SALES_ORDER`, Sales Order creation/confirmation/cancellation | Order `SO-2024-0001` transitions `DRAFT` -> `CONFIRMED` |
| **Phase 3: Purchasing & Inventory** | Suppliers, MRP requisitions, POs, Goods Receipt, Stock Ledger & Reservations | `V2` schema, `PKG_INVENTORY`, `PKG_PURCHASING`, WAC valuation | 3,000m fabric shortage requisition -> PO -> GR updates `ON_HAND` & `STOCK_MOVEMENTS` |
| **Phase 4: Manufacturing** | BOMs, routings, production orders, release gate, WIP operations | `V3` schema, `PKG_PRODUCTION`, Cutting/Sewing/Finishing/Packing WIP UI | Release fails on short stock (`409`); succeeds after GR or override |
| **Phase 5: Quality & Maintenance** | Inspections, defects, NCR/CAPA, assets, 500-hr PM schedules & work orders | `PKG_QUALITY`, NCR auto-open on failure, asset PM alerts | Failed inspection opens NCR; PM alert triggers at `500` hrs |
| **Phase 6: Finance & Export** | Chart of accounts, AP/AR invoices, payments, order costing, packing lists & shipments | `V4` schema, `PKG_FINANCE`, `PKG_EXPORT` | `$49,000` cost vs `$70,000` revenue shows `$21,000` (`30%`) gross profit; shipment completes order |
| **Phase 7: Reporting & Integrations** | Executive KPI dashboard, PL/SQL reports, RabbitMQ workers, MinIO docs, barcodes | `V5` views, `PKG_REPORTING`, Metabase setup, email/PDF workers | Live dashboard reflects 10,000-trouser order KPIs |
| **Phase 8: Implementation & Ops** | Data migration dry run, UAT execution, CI/CD, Prometheus/Grafana, runbooks | GitHub Actions pipeline, UAT sign-off, backup & rollback drill | 100% UAT critical pass; production release tagged |

---

## 3. Definition of Done (DoD) per Phase

1. Flyway/Oracle SQL migration executes cleanly on a fresh `gvenzl/oracle-free` container.
2. Backend unit tests (JUnit 5 + Mockito) and Oracle Testcontainers integration tests pass.
3. OpenAPI 3.1 contract (`docs/api/openapi.yaml`) matches implemented DTOs and endpoints.
4. RBAC annotations verified for positive and `403 Forbidden` negative cases.
5. Frontend Playwright smoke test verifies the new screens end-to-end.
