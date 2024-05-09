-- ============================================================================
-- PKG_FINANCE: Garment order costing, invoicing & payment settlement
-- ============================================================================
CREATE OR REPLACE PACKAGE pkg_finance AS
    PROCEDURE calculate_order_costing(
        p_sales_order_id   IN NUMBER,
        p_fabric_cost      IN NUMBER,
        p_accessories_cost IN NUMBER,
        p_labor_cost       IN NUMBER,
        p_overhead_cost    IN NUMBER,
        p_packaging_cost   IN NUMBER,
        p_export_cost      IN NUMBER
    );

    PROCEDURE record_payment(
        p_invoice_id     IN NUMBER,
        p_amount         IN NUMBER,
        p_payment_method IN VARCHAR2,
        p_reference_no   IN VARCHAR2,
        p_user_id        IN NUMBER
    );
END pkg_finance;
/

CREATE OR REPLACE PACKAGE BODY pkg_finance AS

    PROCEDURE calculate_order_costing(
        p_sales_order_id   IN NUMBER,
        p_fabric_cost      IN NUMBER,
        p_accessories_cost IN NUMBER,
        p_labor_cost       IN NUMBER,
        p_overhead_cost    IN NUMBER,
        p_packaging_cost   IN NUMBER,
        p_export_cost      IN NUMBER
    ) IS
        v_revenue     NUMBER(15,2);
        v_total_qty   NUMBER(12,2);
        v_total_cost  NUMBER(15,2);
        v_profit      NUMBER(15,2);
        v_margin      NUMBER(6,2);
        v_cost_per_pc NUMBER(12,4);
    BEGIN
        SELECT so.total_amount, NVL(SUM(sol.quantity), 0)
          INTO v_revenue, v_total_qty
          FROM sales_orders so
          JOIN sales_order_lines sol ON sol.order_id = so.order_id
         WHERE so.order_id = p_sales_order_id
         GROUP BY so.total_amount;

        v_total_cost := NVL(p_fabric_cost, 0) + NVL(p_accessories_cost, 0) + NVL(p_labor_cost, 0)
                      + NVL(p_overhead_cost, 0) + NVL(p_packaging_cost, 0) + NVL(p_export_cost, 0);
        v_profit := v_revenue - v_total_cost;
        v_margin := CASE WHEN v_revenue > 0 THEN ROUND((v_profit / v_revenue) * 100, 2) ELSE 0 END;
        v_cost_per_pc := CASE WHEN v_total_qty > 0 THEN ROUND(v_total_cost / v_total_qty, 4) ELSE 0 END;

        MERGE INTO order_costings oc
        USING (SELECT p_sales_order_id AS so_id FROM dual) src
        ON (oc.sales_order_id = src.so_id)
        WHEN MATCHED THEN
            UPDATE SET
                oc.fabric_cost       = p_fabric_cost,
                oc.accessories_cost  = p_accessories_cost,
                oc.labor_cost        = p_labor_cost,
                oc.overhead_cost     = p_overhead_cost,
                oc.packaging_cost    = p_packaging_cost,
                oc.export_cost       = p_export_cost,
                oc.total_actual_cost = v_total_cost,
                oc.total_revenue     = v_revenue,
                oc.gross_profit      = v_profit,
                oc.gross_margin_pct  = v_margin,
                oc.cost_per_garment  = v_cost_per_pc,
                oc.calculated_at     = SYSTIMESTAMP
        WHEN NOT MATCHED THEN
            INSERT (
                sales_order_id, fabric_cost, accessories_cost, labor_cost, overhead_cost,
                packaging_cost, export_cost, total_actual_cost, total_revenue,
                gross_profit, gross_margin_pct, cost_per_garment
            ) VALUES (
                p_sales_order_id, p_fabric_cost, p_accessories_cost, p_labor_cost, p_overhead_cost,
                p_packaging_cost, p_export_cost, v_total_cost, v_revenue,
                v_profit, v_margin, v_cost_per_pc
            );
    END calculate_order_costing;

    PROCEDURE record_payment(
        p_invoice_id     IN NUMBER,
        p_amount         IN NUMBER,
        p_payment_method IN VARCHAR2,
        p_reference_no   IN VARCHAR2,
        p_user_id        IN NUMBER
    ) IS
        v_total  NUMBER(15,2);
        v_paid   NUMBER(15,2);
        v_status invoices.status%TYPE;
    BEGIN
        SELECT total_amount, paid_amount, status
          INTO v_total, v_paid, v_status
          FROM invoices
         WHERE invoice_id = p_invoice_id
           FOR UPDATE;

        IF v_status IN ('PAID', 'VOID') THEN
            RAISE_APPLICATION_ERROR(-20040, 'INVALID_INVOICE_STATE: Cannot post payment to PAID or VOID invoice');
        END IF;

        INSERT INTO payments (payment_number, invoice_id, amount, payment_method, reference_no, created_by)
        VALUES ('PAY-' || TO_CHAR(SYSTIMESTAMP, 'YYYYMMDDHH24MISSFF3'), p_invoice_id, p_amount, p_payment_method, p_reference_no, p_user_id);

        UPDATE invoices
           SET paid_amount = v_paid + p_amount,
               status      = CASE WHEN (v_paid + p_amount) >= v_total THEN 'PAID' ELSE 'PARTIALLY_PAID' END
         WHERE invoice_id  = p_invoice_id;
    END record_payment;

END pkg_finance;
/
-- database update on 2024-09-09
