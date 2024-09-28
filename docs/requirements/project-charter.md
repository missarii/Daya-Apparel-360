# Project Charter — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Project Name** | Daya Apparel 360 — Enterprise Apparel Manufacturing & Export ERP |
| **Document ID** | DA360-DOC-001 |
| **Version** | 1.0 |
| **Classification** | Official Enterprise ERP Implementation — Daya Apparel Export (Pvt) Ltd |
| **Project Lead** | Team Leader, ERP & Enterprise Systems |

---

## 1. Executive Summary

**Daya Apparel 360** is the official centralized Enterprise Resource Planning (ERP) system being developed and delivered for **Daya Apparel Export (Pvt) Ltd** to manage the end-to-end operational lifecycle of its garment manufacturing and export operations.

Led by the newly joined Team Leader, this updated version unifies company departments onto one enterprise software architecture with standardized ERP workflows, advanced Oracle SQL and PL/SQL engineering, full-stack web delivery, UAT governance, and production DevOps operations.

---

## 2. Project Objectives

1. **Unified Operational Backbone:** Replace fragmented department spreadsheets with a single Oracle-backed modular monolith connecting Sales, Purchasing, Warehouse, Manufacturing, Quality, Finance, Maintenance, Export, and Support.
2. **End-to-End Traceability:** Connect every customer sales order line to material requirements (MRP), inventory ledger movements, production operations, quality inspections/NCRs, costings, customer invoices, and export shipments.
3. **Database-Centric Business Integrity:** Implement critical transactional invariants, ledger updates, costing rollups, and operational reporting using Oracle SQL and PL/SQL packages.
4. **Vertical Slice Delivery:** Prioritize a complete, working **Order-to-Export vertical slice** (10,000 trousers scenario) before expanding auxiliary capabilities.
5. **Production-Grade Lifecycle:** Deliver formal documentation, automated tests, Docker-based deployment with Oracle Database Free, observability, and UAT/release governance.

---

## 3. Scope Boundaries

### 3.1 In Scope
- **Organization & Administration:** Multi-company/factory/department hierarchy, users, RBAC roles, approval hierarchies, currencies, fiscal periods.
- **Sales & CRM:** Customer master, contacts, addresses, garment styles, quotations, sales orders, confirmation/cancellation workflows.
- **Purchasing & SCM:** Supplier master, purchase requisitions (auto-generated from shortages), purchase orders, approvals, goods receipt, invoice matching.
- **Warehouse & Inventory:** Warehouses/locations, fabric rolls & material batches, barcode labels, stock ledger movements, reservations, transfers, valuation.
- **Manufacturing & Production:** Bills of Materials (BOM), routings, production plans, production orders, cutting/sewing/finishing/packing WIP tracking, variance analysis.
- **Quality & NCR:** Incoming, in-process, and final inspections, defect tracking, Non-Conformance Reports (NCR), CAPA (corrective/preventive actions).
- **Finance & Costing:** Chart of accounts, AP/AR, customer/supplier invoices, payments, general ledger postings, planned vs. actual order costing & profitability.
- **Project Management:** Order-level project milestones, tasks, budgets, and milestone tracking.
- **Service & Maintenance:** Machinery asset registry, operating-hour preventive schedules, breakdown tickets, maintenance work orders, spare parts.
- **Export & Logistics:** Shipment planning, carton & container management, packing lists, simulated export documentation, delivery confirmation.
- **Reporting & Support:** Executive KPI dashboards, operational SQL/PL-SQL reports, support tickets, change requests, release records.

### 3.2 Out of Scope (Phase 1–8 Core)
- Live EDI/customs gateway integrations with government port/customs authorities (simulated export documents only).
- Payroll, statutory tax filing, and multi-country statutory accounting localization.
- Autonomous AI decision-making that bypasses deterministic ERP transaction controls (AI demand forecasting is post-core optional only).

---

## 4. Stakeholders & Governance Roles

| Role | Responsibility in Project |
| --- | --- |
| **Team Leader / ERP Architect** | Overall project leadership, system design, Spring Boot modular monolith, Oracle schema & PL/SQL packages |
| **ERP Business Analyst** | BRD, SRS, functional workflows, BOM/costing rules, UAT scenario verification |
| **Department Subject Matter Leads** | Sales Manager, Procurement Officer, Warehouse Officer, Production Manager, Quality Inspector, Accountant, Export Coordinator |
| **DevOps / Release Engineer** | Docker Compose, Oracle Free containerization, GitHub Actions CI/CD, Prometheus/Grafana |
| **ERP Support Lead** | Support ticket SLA workflow, change requests, user manual, training |

---

## 5. Success Criteria

| Metric | Target |
| --- | --- |
| **Order-to-Export Vertical Slice** | Full 10,000-trouser scenario executes end-to-end without manual DB edits |
| **Inventory Accuracy** | 100% of balance changes backed by immutable `STOCK_MOVEMENTS` ledger rows |
| **Oracle PL/SQL Coverage** | All 8 core domain packages (`PKG_*`) compile cleanly with automated integration tests |
| **Security Compliance** | RBAC enforced on every endpoint; zero plaintext secrets in code or VCS |
| **UAT Sign-off** | 100% pass rate on critical Order-to-Export UAT scenarios prior to release |
