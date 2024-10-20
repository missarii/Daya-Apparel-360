# User Manual — Daya Apparel 360

| Metadata | Value |
| --- | --- |
| **Document ID** | DA360-DOC-015 |
| **Version** | 1.0 |
| **Audience** | Departmental ERP Operators & Managers |

---

## 1. Getting Started

1. Open the Daya Apparel 360 web portal (`https://erp.dayaapparel.local`).
2. Sign in with your assigned username and password. Your sidebar menu automatically displays only the modules permitted by your ERP role.
3. Use the top search bar to locate Sales Orders (`SO-*`), Purchase Orders (`PO-*`), Production Orders (`PRO-*`), or NCRs (`NCR-*`).

---

## 2. Departmental Quick Guides

### 2.1 Sales & Merchandising (`SALES_MANAGER`)
- **Register Customer:** Go to **Sales -> Customers -> New Customer**. Ensure status is `ACTIVE` and payment terms (e.g., `LC 60 Days`) are recorded.
- **Create & Confirm Sales Order:** Go to **Sales -> Sales Orders -> Create Order**, select buyer, style, quantity (e.g., `10,000`), and unit price (`$7.00`). Save as `DRAFT`, verify delivery date, and click **Confirm Order**. Confirmation automatically triggers material shortage calculation.

### 2.2 Purchasing (`PROCUREMENT_OFFICER`)
- **Review Shortages:** Go to **Purchasing -> Purchase Requisitions** to view MRP-generated shortages (e.g., `3,000 m` fabric).
- **Issue PO:** Click **Convert to PO**, choose an `ACTIVE` supplier, verify unit cost and expected delivery date, and click **Approve PO**.

### 2.3 Warehouse & Inventory (`WAREHOUSE_OFFICER`)
- **Receive Materials:** Go to **Warehouse -> Goods Receipt**, select the approved PO, enter received quantity, supplier delivery note, and fabric roll batch/barcode, then click **Post Receipt**.
- **Check Stock:** Open **Warehouse -> Inventory Balances** to monitor `On-hand`, `Reserved`, and `Available` quantities.
- **Issue to Production:** Open **Warehouse -> Material Issue** to issue reserved fabric and accessories to a released Production Order.

### 2.4 Manufacturing (`PRODUCTION_MANAGER`)
- **Create & Release Production Order:** Go to **Manufacturing -> Production Orders -> New**, link the sales order line and production line (`LINE-A1`), and click **Release**. If materials are short, resolve the shortage first (or apply an authorized override).
- **Track WIP:** Under **Operations**, record completed and rejected quantities for **Cutting -> Sewing -> Finishing -> Packing**.

### 2.5 Quality Assurance (`QUALITY_INSPECTOR`)
- **Record Inspection:** Go to **Quality -> Inspections -> New**, select the Production Order and stage (`CUTTING`, `SEWING`, or `FINAL`), enter inspected and defective counts.
- **Manage NCRs:** If defect rate exceeds threshold (e.g., `> 2.5%`), open the auto-created record in **Quality -> NCRs**, document root cause and CAPA, and click **Close NCR** once verified.

### 2.6 Finance & Export (`ACCOUNTANT`, `WAREHOUSE_OFFICER`)
- **Order Costing & Invoicing:** Open **Finance -> Order Costing** to inspect Fabric, Trim, Labor, Overhead, Packaging, and Export costs alongside Gross Profit. Generate the buyer invoice under **Finance -> Invoices**.
- **Pack & Ship:** Open **Export -> Shipments -> New**, attach the Packing List (cartons, weights, CBM), and click **Dispatch Shipment** to complete the order.

### 2.7 Need Help?
Click **Support -> Submit Ticket** in the bottom-left sidebar, select the impacted module and priority, and attach a screenshot or order number.
