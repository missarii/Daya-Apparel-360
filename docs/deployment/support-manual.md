# Support Manual — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-013 |
| **Version** | 1.0 |
| **Related Docs** | [Deployment Guide](deployment-guide.md), [User Manual](../user-manual/user-manual.md) |

---

## 1. Support Workflow & SLA Matrix

```text
User Reports Issue -> Support Ticket (OPEN) -> L1 Triage -> L2 Analysis / L3 Engineering Fix -> UAT -> Release -> Ticket Closure
```

| Priority | Definition | First Response SLA | Target Resolution SLA |
| --- | --- | --- | --- |
| **CRITICAL (P1)** | Production down, login broken, or shipment/invoicing halted | `15 min` | `4 hours` |
| **HIGH (P2)** | Single module blocked (e.g., PO approval or Goods Receipt error) | `1 hour` | `1 business day` |
| **MEDIUM (P3)** | Non-blocking workflow issue or report formatting error | `4 hours` | `3 business days` |
| **LOW (P4)** | How-to question or minor UI enhancement | `1 business day` | `Next scheduled release` |

---

## 2. Diagnostic Runbooks

### 2.1 Order Confirmation or Production Release Returns `409 Conflict`
- **`CUSTOMER_INACTIVE`:** Verify `CUSTOMERS.STATUS = 'ACTIVE'` for the buyer.
- **`INSUFFICIENT_MATERIAL`:** Query `V_MATERIAL_SHORTAGES` for the linked sales order. Either receive pending PO stock via Goods Receipt or obtain `PRODUCTION_MANAGER` material override authorization.

### 2.2 Inventory Discrepancy Investigation
1. Never directly edit `INVENTORY_BALANCES`.
2. Inspect `STOCK_MOVEMENTS` ordered by `CREATED_AT` for the `WAREHOUSE_ID` and `ITEM_ID`.
3. Reconcile physical count; if a variance exists, post a documented `ADJUSTMENT_IN` or `ADJUSTMENT_OUT` via `PKG_INVENTORY.POST_MOVEMENT`.

### 2.3 Oracle Connection Pool or RabbitMQ Queue Backlog
- **Backend Health:** Check `/actuator/health` and Grafana HikariCP active/pending threads panel.
- **Oracle Locks:** Query `V$SESSION` / `DBA_BLOCKERS` if PL/SQL `FOR UPDATE` transactions wait abnormally.
- **RabbitMQ DLQ:** Inspect `erp.*.dlq` queues in RabbitMQ Management (`:15672`) for failed email/MRP payloads, fix root cause, and replay messages.
