-- ============================================================================
-- Daya Apparel 360 - Seed Data (10,000-Trouser Order-to-Export Scenario)
-- Target: Oracle Database Free (23c / 23ai)
-- ============================================================================

INSERT INTO companies (company_code, company_name, base_currency, created_by)
VALUES ('DAYA-LK', 'Daya Apparel Export (Pvt) Ltd', 'USD', 1);

INSERT INTO factories (company_id, factory_code, factory_name, location_city, daily_capacity_pcs, created_by)
VALUES (1, 'FAC-COL-01', 'Colombo Main Garment Plant', 'Colombo', 4500, 1);

INSERT INTO departments (factory_id, dept_code, dept_name, created_by) VALUES (1, 'SALES', 'Sales & Merchandising', 1);
INSERT INTO departments (factory_id, dept_code, dept_name, created_by) VALUES (1, 'SCM', 'Purchasing & Warehouse', 1);
INSERT INTO departments (factory_id, dept_code, dept_name, created_by) VALUES (1, 'MFG', 'Cutting, Sewing & Finishing', 1);
INSERT INTO departments (factory_id, dept_code, dept_name, created_by) VALUES (1, 'QA', 'Quality Assurance & NCR', 1);
INSERT INTO departments (factory_id, dept_code, dept_name, created_by) VALUES (1, 'FIN', 'Finance & Costing', 1);

INSERT INTO roles (role_code, role_name, description) VALUES ('ERP_ADMIN', 'ERP Administrator', 'Full system administration');
INSERT INTO roles (role_code, role_name, description) VALUES ('SALES_MANAGER', 'Sales Manager', 'CRM and sales orders');
INSERT INTO roles (role_code, role_name, description) VALUES ('PROCUREMENT_OFFICER', 'Procurement Officer', 'Purchasing and suppliers');
INSERT INTO roles (role_code, role_name, description) VALUES ('WAREHOUSE_OFFICER', 'Warehouse Officer', 'Inventory and shipments');
INSERT INTO roles (role_code, role_name, description) VALUES ('PRODUCTION_MANAGER', 'Production Manager', 'Manufacturing and maintenance');
INSERT INTO roles (role_code, role_name, description) VALUES ('QUALITY_INSPECTOR', 'Quality Inspector', 'Inspections and NCR');
INSERT INTO roles (role_code, role_name, description) VALUES ('ACCOUNTANT', 'Accountant', 'Finance, invoicing and costing');
INSERT INTO roles (role_code, role_name, description) VALUES ('EXECUTIVE', 'Executive', 'Management KPIs and reports');

-- Sample BCrypt hash placeholder ($2a$12$... replace via app bootstrap in runtime)
INSERT INTO users (company_id, factory_id, department_id, username, email, password_hash, full_name, created_by)
VALUES (1, 1, 1, 'admin', 'admin@daya360.local', '$2a$12$PLACEHOLDER_HASH_CHANGE_ON_BOOTSTRAP', 'System Administrator', 1);

INSERT INTO user_roles (user_id, role_id) VALUES (1, 1);

INSERT INTO fiscal_periods (company_id, period_code, start_date, end_date, status)
VALUES (1, 'FY2024-Q4', DATE '2024-10-01', DATE '2024-12-31', 'OPEN');

-- Customer & Style
INSERT INTO customers (customer_code, customer_name, country, currency_code, payment_terms, created_by)
VALUES ('CUST-UK-001', 'Northbridge Apparel UK Ltd', 'United Kingdom', 'USD', 'LC 60 Days', 1);

INSERT INTO product_styles (style_code, style_name, category, standard_sam, target_fob_price, created_by)
VALUES ('STY-TRS-101', 'Classic Chino Export Trouser', 'TROUSERS', 22.50, 7.00, 1);

INSERT INTO product_sizes (size_code, sort_order) VALUES ('32', 1);
INSERT INTO product_colors (color_code, color_name) VALUES ('NVY', 'Classic Navy');

-- Materials & Warehouse (12,000 m fabric on hand -> 3,000 m shortage for 10,000 trousers @ 1.5 m)
INSERT INTO items (item_code, item_name, item_type, uom, standard_cost, reorder_level, created_by)
VALUES ('FAB-TWL-01', 'Cotton Twill Chino Fabric 280GSM', 'FABRIC', 'METER', 1.6667, 5000, 1);
INSERT INTO items (item_code, item_name, item_type, uom, standard_cost, reorder_level, created_by)
VALUES ('ACC-BTN-01', '4-Hole Horn Resin Button', 'ACCESSORY', 'PCS', 0.0500, 10000, 1);
INSERT INTO items (item_code, item_name, item_type, uom, standard_cost, reorder_level, created_by)
VALUES ('ACC-ZIP-01', 'YKK Brass Trouser Zipper 18cm', 'ACCESSORY', 'PCS', 0.2500, 2000, 1);
INSERT INTO items (item_code, item_name, item_type, uom, standard_cost, reorder_level, created_by)
VALUES ('ACC-THR-01', 'Polyester Core Spun Sewing Thread', 'ACCESSORY', 'METER', 0.0025, 50000, 1);

INSERT INTO suppliers (supplier_code, supplier_name, country, lead_time_days, created_by)
VALUES ('SUP-TEX-01', 'Lanka Heritage Textiles', 'Sri Lanka', 10, 1);

INSERT INTO warehouses (factory_id, warehouse_code, warehouse_name, warehouse_type)
VALUES (1, 'WH-RM-01', 'Colombo Raw Material Warehouse', 'RAW_MATERIAL');
INSERT INTO warehouses (factory_id, warehouse_code, warehouse_name, warehouse_type)
VALUES (1, 'WH-FG-01', 'Colombo Finished Goods Warehouse', 'FINISHED_GOODS');

INSERT INTO inventory_balances (warehouse_id, item_id, on_hand_qty, reserved_qty, avg_unit_cost)
VALUES (1, 1, 12000, 0, 1.6667);
INSERT INTO inventory_balances (warehouse_id, item_id, on_hand_qty, reserved_qty, avg_unit_cost)
VALUES (1, 2, 50000, 0, 0.0500);
INSERT INTO inventory_balances (warehouse_id, item_id, on_hand_qty, reserved_qty, avg_unit_cost)
VALUES (1, 3, 15000, 0, 0.2500);
INSERT INTO inventory_balances (warehouse_id, item_id, on_hand_qty, reserved_qty, avg_unit_cost)
VALUES (1, 4, 250000, 0, 0.0025);

-- BOM for 1 Trouser: 1.5m Fabric, 4 Buttons, 1 Zipper, 20m Thread
INSERT INTO bills_of_materials (product_style_id, bom_version, is_active, created_by)
VALUES (1, 'V1.0', 'Y', 1);

INSERT INTO bom_lines (bom_id, item_id, qty_per_garment, wastage_pct) VALUES (1, 1, 1.5000, 0);
INSERT INTO bom_lines (bom_id, item_id, qty_per_garment, wastage_pct) VALUES (1, 2, 4.0000, 0);
INSERT INTO bom_lines (bom_id, item_id, qty_per_garment, wastage_pct) VALUES (1, 3, 1.0000, 0);
INSERT INTO bom_lines (bom_id, item_id, qty_per_garment, wastage_pct) VALUES (1, 4, 20.0000, 0);

-- Standard Routing
INSERT INTO routings (product_style_id, sequence_no, operation_code, operation_name, std_minutes_per_pc) VALUES (1, 10, 'CUTTING', 'Fabric Spreading & Cutting', 3.50);
INSERT INTO routings (product_style_id, sequence_no, operation_code, operation_name, std_minutes_per_pc) VALUES (1, 20, 'SEWING', 'Assembly & Overlock Sewing', 14.00);
INSERT INTO routings (product_style_id, sequence_no, operation_code, operation_name, std_minutes_per_pc) VALUES (1, 30, 'FINISHING', 'Thread Trimming & Pressing', 3.00);
INSERT INTO routings (product_style_id, sequence_no, operation_code, operation_name, std_minutes_per_pc) VALUES (1, 40, 'PACKING', 'Folding, Tagging & Carton Packing', 2.00);

-- Sample Sales Order: 10,000 Trousers @ $7.00 = $70,000
INSERT INTO sales_orders (order_number, customer_id, factory_id, order_date, required_delivery_date, currency_code, status, total_amount, created_by)
VALUES ('SO-2024-0001', 1, 1, DATE '2024-12-01', DATE '2027-01-30', 'USD', 'DRAFT', 70000.00, 1);

INSERT INTO sales_order_lines (order_id, product_style_id, size_id, color_id, quantity, unit_price, line_total)
VALUES (1, 1, 1, 1, 10000, 7.00, 70000.00);

-- Sample Asset (500-hr PM rule)
INSERT INTO assets (asset_code, asset_name, factory_id, production_line, pm_interval_hours, current_operating_hours, last_pm_hours, status)
VALUES ('MAC-JUKI-001', 'Juki DDL-8700 Lockstitch Machine #1', 1, 'LINE-A1', 500, 480, 0, 'OPERATIONAL');

COMMIT;
-- database update on 2024-10-17
-- database update on 2024-06-20
