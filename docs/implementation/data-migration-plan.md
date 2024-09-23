# Data Migration Plan — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-010 |
| **Version** | 1.0 |
| **Related Docs** | [Database Design](../database/database-design.md), [UAT Plan](../uat/uat-plan.md) |

---

## 1. Migration Objectives

Safely migrate legacy master data (Customers, Suppliers, Garment Styles, BOMs, Machinery Assets) and opening balances (Warehouse Stock, Open Sales Orders, Open POs, AP/AR balances) into Daya Apparel 360's Oracle database with zero financial or inventory discrepancies.

---

## 2. Migration Sequence (Dependency Order)

1. **Wave 1 — Organization & Security:** Companies, Factories, Departments, Users, Roles, Open Fiscal Periods.
2. **Wave 2 — Master Data:** Customers, Contacts, Addresses, Suppliers, Items (Fabrics/Accessories), Warehouses, Locations, Product Styles, BOMs, Routings, Assets.
3. **Wave 3 — Opening Inventory Balances:** Physical stock count imported via `PKG_INVENTORY.POST_MOVEMENT` (`ADJUSTMENT_IN`) so every opening balance has an initial ledger row and batch record.
4. **Wave 4 — Open Transactions:** In-flight Sales Orders, Open Purchase Orders, Active Production Orders, Open AR/AP Invoices.

---

## 3. ETL & Validation Pipeline

```text
Legacy CSV/Excel -> Staging Tables (STG_*) -> PL/SQL Validation Script -> Production Tables
                                                   │
                                            Reject Log Table
```

### Mandatory Pre-Load Cleansing Checks
- No duplicate `CUSTOMER_CODE`, `SUPPLIER_CODE`, `ITEM_CODE`, or `STYLE_CODE`.
- All dates conform to ISO `YYYY-MM-DD`; `REQUIRED_DELIVERY_DATE >= ORDER_DATE`.
- Inventory quantities `>= 0` and unit costs `>= 0`.
- Every BOM line references an active `ITEM_ID` and valid `UOM`.

---

## 4. Cutover & Reconciliation Checklist

| Check | Verification Method | Acceptance Threshold |
| --- | --- | --- |
| Master record counts | `COUNT(*)` comparison legacy extract vs. Oracle | 100% match |
| Opening inventory valuation | `SUM(on_hand_qty * avg_unit_cost)` in `V_INVENTORY_AVAILABILITY` | Exact match to Finance stock sheet (`+/- $0.01` rounding) |
| Open AR/AP totals | `SUM(total_amount - paid_amount)` by invoice type | 100% match to Trial Balance |
| Dry run rehearsal | Full run on Staging Oracle Free container before Go-Live | Zero unhandled SQL errors |
