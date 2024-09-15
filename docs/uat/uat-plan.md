# User Acceptance Testing (UAT) Plan — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-011 |
| **Version** | 1.0 |
| **Related Docs** | [BRD](../requirements/brd.md), [SRS](../requirements/srs.md), [Implementation Plan](../implementation/implementation-plan.md) |

---

## 1. UAT Scope & Entry Criteria

UAT validates that Daya Apparel 360 satisfies business workflows across all departments prior to production cutover.

**Entry Criteria:** All Phases 1–7 integration tests pass; Staging environment deployed with seed/migrated data; role-based test accounts provisioned for all 8 ERP roles.

---

## 2. Core End-to-End UAT Scenarios (10,000-Trouser Benchmark)

| UAT ID | Role | Scenario & Action | Expected Result |
| --- | --- | --- | --- |
| **UAT-01** | `SALES_MANAGER` | Register customer `CUST-UK-001` (`ACTIVE`), create `SO-2024-0001` for `10,000` trousers @ `$7.00` | Order created in `DRAFT`, `total_amount = $70,000.00` |
| **UAT-02** | `SALES_MANAGER` | Confirm `SO-2024-0001` via `/sales-orders/{id}/confirm` | Status becomes `CONFIRMED`; `STATUS_HISTORY` logged; MRP detects `3,000 m` fabric shortage (`15,000 - 12,000`) and creates Purchase Requisition |
| **UAT-03** | `PROCUREMENT_OFFICER` | Convert shortage requisition to PO and approve PO for `3,000 m` fabric | PO status becomes `APPROVED` |
| **UAT-04** | `WAREHOUSE_OFFICER` | Post Goods Receipt for `3,000 m` fabric with batch/barcode | `STOCK_MOVEMENTS` gains `+3,000` row; `ON_HAND_QTY` becomes `15,000 m`; PO status `RECEIVED` |
| **UAT-05** | `PRODUCTION_MANAGER` | Attempt to release production order *before* full stock vs. *after* receipt | Pre-receipt fails with `409 INSUFFICIENT_MATERIAL` (unless override); post-receipt succeeds -> `RELEASED`, sales order -> `IN_PRODUCTION` |
| **UAT-06** | `PRODUCTION_MANAGER` | Record Cutting, Sewing, Finishing, Packing operation quantities | `PRODUCTION_OPERATIONS` WIP updates; final Packing marks production order `COMPLETED` |
| **UAT-07** | `QUALITY_INSPECTOR` | Log sewing inspection with `8` defects out of `100` garments | `defect_rate_pct = 8.00%`, result `FAILED`, NCR auto-created in `OPEN` status |
| **UAT-08** | `QUALITY_INSPECTOR` | Record CAPA and close NCR; record `PASSED` `FINAL` inspection | NCR status `CLOSED`; final lot cleared for packing/export |
| **UAT-09** | `ACCOUNTANT` | Calculate order costing (`$25k` fabric, `$5k` trim, `$12k` labor, `$4k` OH, `$3k` pack/export) & issue AR invoice | `total_actual_cost = $49,000`, `cost_per_garment = $4.90`, `gross_profit = $21,000` (`30.00%` margin) |
| **UAT-10** | `WAREHOUSE_OFFICER` | Create packing list, book FOB shipment, and dispatch `10,000` trousers | Shipment `DISPATCHED`; `SO-2024-0001` transitions to `COMPLETED`; Executive Dashboard updates OTD & KPIs |
| **UAT-11** | `WAREHOUSE_OFFICER` | Attempt to approve supplier payment or release production override | Blocked with `403 Forbidden` (RBAC negative test) |

---

## 3. Defect Severity & Sign-Off Rules

- **Severity 1 (Blocker):** Data corruption, wrong inventory/financial math, RBAC bypass -> **0 allowed for Go-Live**.
- **Severity 2 (Major):** Workflow workaround required -> **0 open critical-path majors**.
- **Severity 3 (Minor):** Cosmetic UI or non-blocking label issue -> Deferrable to next patch release.

**Go-Live Sign-Off:** Requires written approval from Department Leads (Sales, SCM, Manufacturing, QA, Finance) and ERP Architect.
