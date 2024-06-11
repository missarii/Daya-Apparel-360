# Oracle Database Free — Schema, Migrations & PL/SQL Packages

This directory contains the Oracle Database DDL, analytical views, PL/SQL domain packages, and benchmark scenario seed data for **Daya Apparel 360**.

## Contents

- `migrations/`
  - `V1__core_org_crm_sales.sql` — Companies, factories, departments, RBAC users/roles, fiscal periods, CRM, product styles, quotations, sales orders.
  - `V2__scm_inventory_purchasing.sql` — Items, suppliers, warehouses, locations, batches, balances, immutable `STOCK_MOVEMENTS`, reservations, purchase requisitions, POs.
  - `V3__manufacturing_quality.sql` — BOMs, routings, production orders, WIP operations, quality inspections, defects, NCR records.
  - `V4__finance_project_maintenance_export_support.sql` — Chart of accounts, invoices, payments, order costings, projects/milestones, assets/maintenance, shipments/packing lists, support tickets, change requests, release records, status history, audit logs.
- `views/`
  - `V5__reporting_views.sql` — Live Oracle SQL reporting views (`V_INVENTORY_AVAILABILITY`, `V_MATERIAL_SHORTAGES`, `V_PRODUCTION_PROGRESS`, `V_QUALITY_LINE_DEFECTS`, `V_ORDER_PROFITABILITY`, `V_EXECUTIVE_KPIS`).
- `packages/`
  - `pkg_sales_order.sql`, `pkg_inventory.sql`, `pkg_purchasing.sql`, `pkg_production.sql`, `pkg_quality.sql`, `pkg_finance.sql`, `pkg_export.sql`, `pkg_reporting.sql`
- `seed-data/`
  - `V6__seed_trouser_scenario.sql` — Loads the 10,000-trouser Order-to-Export master and initial order data.

## Running Locally with Oracle Database Free (Docker)

1. Start Oracle Database Free:
   ```bash
   docker run -d --name daya-oracle \
     -p 1521:1521 \
     -e ORACLE_PASSWORD=DayaStrongPass123 \
     -e APP_USER=daya_erp \
     -e APP_USER_PASSWORD=DayaErpPass123 \
     gvenzl/oracle-free:23-slim
   ```
2. Wait until the container reports healthy (`docker logs -f daya-oracle`).
3. Execute migrations, views, packages, and seed data via SQLcl / SQL*Plus:
   ```bash
   sqlplus daya_erp/DayaErpPass123@//localhost:1521/FREEPDB1 <<EOF
   @migrations/V1__core_org_crm_sales.sql
   @migrations/V2__scm_inventory_purchasing.sql
   @migrations/V3__manufacturing_quality.sql
   @migrations/V4__finance_project_maintenance_export_support.sql
   @views/V5__reporting_views.sql
   @packages/pkg_inventory.sql
   @packages/pkg_sales_order.sql
   @packages/pkg_purchasing.sql
   @packages/pkg_production.sql
   @packages/pkg_quality.sql
   @packages/pkg_finance.sql
   @packages/pkg_export.sql
   @packages/pkg_reporting.sql
   @seed-data/V6__seed_trouser_scenario.sql
   EOF
   ```
4. Verify the 10,000-trouser scenario via PL/SQL:
   - Confirm order `1`: `EXEC pkg_sales_order.confirm_order(1, 1);`
   - Generate MRP requisitions (creates 3,000m fabric shortage requisition): `EXEC pkg_purchasing.generate_mrp_requisitions(1, 1);`
   - Query shortage view: `SELECT * FROM v_material_shortages WHERE order_id = 1;`
- database update on 2024-06-26
- database update on 2024-06-11
