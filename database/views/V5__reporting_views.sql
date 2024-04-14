-- ============================================================================
-- Daya Apparel 360 - Analytical & Operational Reporting Views
-- Target: Oracle Database Free (23c / 23ai)
-- ============================================================================

CREATE OR REPLACE VIEW v_inventory_availability AS
SELECT
    w.warehouse_id,
    w.warehouse_code,
    w.warehouse_name,
    i.item_id,
    i.item_code,
    i.item_name,
    i.item_type,
    i.uom,
    ib.on_hand_qty,
    ib.reserved_qty,
    (ib.on_hand_qty - ib.reserved_qty) AS available_qty,
    ib.avg_unit_cost,
    ROUND(ib.on_hand_qty * ib.avg_unit_cost, 2) AS stock_valuation
FROM inventory_balances ib
JOIN warehouses w ON w.warehouse_id = ib.warehouse_id
JOIN items i ON i.item_id = ib.item_id;

CREATE OR REPLACE VIEW v_material_shortages AS
SELECT
    so.order_id,
    so.order_number,
    bl.item_id,
    i.item_code,
    i.item_name,
    i.uom,
    ROUND(SUM(sol.quantity * bl.qty_per_garment * (1 + bl.wastage_pct / 100)), 4) AS gross_required_qty,
    NVL((SELECT SUM(ib.on_hand_qty - ib.reserved_qty)
           FROM inventory_balances ib
          WHERE ib.item_id = bl.item_id), 0) AS available_qty,
    GREATEST(
        0,
        ROUND(SUM(sol.quantity * bl.qty_per_garment * (1 + bl.wastage_pct / 100)), 4)
        - NVL((SELECT SUM(ib.on_hand_qty - ib.reserved_qty)
                 FROM inventory_balances ib
                WHERE ib.item_id = bl.item_id), 0)
    ) AS net_shortage_qty
FROM sales_orders so
JOIN sales_order_lines sol ON sol.order_id = so.order_id
JOIN bills_of_materials bom ON bom.product_style_id = sol.product_style_id AND bom.is_active = 'Y'
JOIN bom_lines bl ON bl.bom_id = bom.bom_id
JOIN items i ON i.item_id = bl.item_id
WHERE so.status IN ('CONFIRMED', 'IN_PRODUCTION')
GROUP BY so.order_id, so.order_number, bl.item_id, i.item_code, i.item_name, i.uom;

CREATE OR REPLACE VIEW v_production_progress AS
SELECT
    po.production_order_id,
    po.prod_order_number,
    so.order_number AS sales_order_number,
    ps.style_code,
    ps.style_name,
    po.production_line,
    po.planned_qty,
    po.completed_qty,
    po.rejected_qty,
    ROUND((po.completed_qty / NULLIF(po.planned_qty, 0)) * 100, 2) AS achievement_pct,
    po.status,
    po.planned_start_date,
    po.planned_end_date
FROM production_orders po
JOIN sales_order_lines sol ON sol.order_line_id = po.sales_order_line_id
JOIN sales_orders so ON so.order_id = sol.order_id
JOIN product_styles ps ON ps.product_style_id = po.product_style_id;

CREATE OR REPLACE VIEW v_quality_line_defects AS
SELECT
    po.production_line,
    ps.style_code,
    qi.stage,
    COUNT(qi.inspection_id) AS inspection_count,
    SUM(qi.inspected_qty) AS total_inspected_qty,
    SUM(qi.defective_qty) AS total_defective_qty,
    ROUND((SUM(qi.defective_qty) / NULLIF(SUM(qi.inspected_qty), 0)) * 100, 2) AS defect_rate_pct
FROM quality_inspections qi
JOIN production_orders po ON po.production_order_id = qi.production_order_id
JOIN product_styles ps ON ps.product_style_id = po.product_style_id
GROUP BY po.production_line, ps.style_code, qi.stage;

CREATE OR REPLACE VIEW v_order_profitability AS
SELECT
    so.order_id,
    so.order_number,
    c.customer_name,
    so.status AS order_status,
    SUM(sol.quantity) AS total_garments,
    so.total_amount AS sales_revenue,
    NVL(oc.total_actual_cost, 0) AS total_actual_cost,
    NVL(oc.cost_per_garment, 0) AS cost_per_garment,
    (so.total_amount - NVL(oc.total_actual_cost, 0)) AS gross_profit,
    ROUND(((so.total_amount - NVL(oc.total_actual_cost, 0)) / NULLIF(so.total_amount, 0)) * 100, 2) AS gross_margin_pct
FROM sales_orders so
JOIN customers c ON c.customer_id = so.customer_id
JOIN sales_order_lines sol ON sol.order_id = so.order_id
LEFT JOIN order_costings oc ON oc.sales_order_id = so.order_id
GROUP BY so.order_id, so.order_number, c.customer_name, so.status, so.total_amount, oc.total_actual_cost, oc.cost_per_garment;

CREATE OR REPLACE VIEW v_executive_kpis AS
SELECT
    (SELECT COUNT(*) FROM sales_orders WHERE status IN ('CONFIRMED', 'IN_PRODUCTION')) AS open_orders_count,
    (SELECT NVL(ROUND((SUM(completed_qty) / NULLIF(SUM(planned_qty), 0)) * 100, 2), 0) FROM production_orders WHERE status IN ('RELEASED', 'IN_PROGRESS', 'COMPLETED')) AS production_output_pct,
    (SELECT NVL(ROUND((SUM(defective_qty) / NULLIF(SUM(inspected_qty), 0)) * 100, 2), 0) FROM quality_inspections) AS quality_defect_pct,
    (SELECT NVL(ROUND((SUM(CASE WHEN s.actual_dispatch <= so.required_delivery_date THEN 1 ELSE 0 END) / NULLIF(COUNT(*), 0)) * 100, 2), 0)
       FROM shipments s JOIN sales_orders so ON so.order_id = s.sales_order_id
      WHERE s.status IN ('DISPATCHED', 'DELIVERED')) AS on_time_delivery_pct
FROM dual;
-- database update on 2024-06-11
