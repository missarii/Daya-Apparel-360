-- ============================================================================
-- PKG_SALES_ORDER: Sales Order lifecycle, validation, and status audit
-- ============================================================================
CREATE OR REPLACE PACKAGE pkg_sales_order AS
    PROCEDURE recalculate_total(p_order_id IN NUMBER);
    PROCEDURE confirm_order(p_order_id IN NUMBER, p_user_id IN NUMBER);
    PROCEDURE cancel_order(p_order_id IN NUMBER, p_reason IN VARCHAR2, p_user_id IN NUMBER);
END pkg_sales_order;
/

CREATE OR REPLACE PACKAGE BODY pkg_sales_order AS

    PROCEDURE recalculate_total(p_order_id IN NUMBER) IS
        v_total NUMBER(15,2);
    BEGIN
        SELECT NVL(SUM(line_total), 0)
          INTO v_total
          FROM sales_order_lines
         WHERE order_id = p_order_id;

        UPDATE sales_orders
           SET total_amount = v_total,
               updated_at   = SYSTIMESTAMP
         WHERE order_id     = p_order_id;
    END recalculate_total;

    PROCEDURE confirm_order(p_order_id IN NUMBER, p_user_id IN NUMBER) IS
        v_status      sales_orders.status%TYPE;
        v_cust_status customers.status%TYPE;
        v_line_count  NUMBER;
    BEGIN
        SELECT so.status, c.status
          INTO v_status, v_cust_status
          FROM sales_orders so
          JOIN customers c ON c.customer_id = so.customer_id
         WHERE so.order_id = p_order_id
           FOR UPDATE OF so.status;

        IF v_cust_status <> 'ACTIVE' THEN
            RAISE_APPLICATION_ERROR(-20002, 'CUSTOMER_INACTIVE: Cannot confirm order for inactive customer');
        END IF;

        IF v_status <> 'DRAFT' THEN
            RAISE_APPLICATION_ERROR(-20001, 'INVALID_ORDER_STATE: Only DRAFT orders can be confirmed');
        END IF;

        SELECT COUNT(*) INTO v_line_count FROM sales_order_lines WHERE order_id = p_order_id;
        IF v_line_count = 0 THEN
            RAISE_APPLICATION_ERROR(-20003, 'EMPTY_ORDER: Order must contain at least one line');
        END IF;

        recalculate_total(p_order_id);

        UPDATE sales_orders
           SET status     = 'CONFIRMED',
               updated_at = SYSTIMESTAMP,
               updated_by = p_user_id
         WHERE order_id   = p_order_id;

        INSERT INTO status_history (entity_name, entity_id, old_status, new_status, reason, changed_by)
        VALUES ('SALES_ORDER', p_order_id, v_status, 'CONFIRMED', 'Confirmed via PKG_SALES_ORDER', p_user_id);

        INSERT INTO audit_logs (entity_name, entity_id, action_name, details, performed_by)
        VALUES ('SALES_ORDER', p_order_id, 'CONFIRM', 'Order transitioned from DRAFT to CONFIRMED', p_user_id);
    END confirm_order;

    PROCEDURE cancel_order(p_order_id IN NUMBER, p_reason IN VARCHAR2, p_user_id IN NUMBER) IS
        v_status sales_orders.status%TYPE;
    BEGIN
        SELECT status INTO v_status
          FROM sales_orders
         WHERE order_id = p_order_id
           FOR UPDATE;

        IF v_status IN ('COMPLETED', 'CANCELLED') THEN
            RAISE_APPLICATION_ERROR(-20004, 'INVALID_ORDER_STATE: Completed or already cancelled order cannot be cancelled');
        END IF;

        UPDATE sales_orders
           SET status              = 'CANCELLED',
               cancellation_reason = p_reason,
               updated_at          = SYSTIMESTAMP,
               updated_by          = p_user_id
         WHERE order_id            = p_order_id;

        FOR r IN (
            SELECT warehouse_id, item_id, SUM(reserved_qty - consumed_qty) AS release_qty
              FROM stock_reservations
             WHERE sales_order_id = p_order_id
               AND status = 'ACTIVE'
             GROUP BY warehouse_id, item_id
        ) LOOP
            UPDATE inventory_balances
               SET reserved_qty = GREATEST(0, reserved_qty - r.release_qty),
                   updated_at   = SYSTIMESTAMP
             WHERE warehouse_id = r.warehouse_id
               AND item_id      = r.item_id;
        END LOOP;

        UPDATE stock_reservations
           SET status = 'RELEASED'
         WHERE sales_order_id = p_order_id
           AND status = 'ACTIVE';

        INSERT INTO status_history (entity_name, entity_id, old_status, new_status, reason, changed_by)
        VALUES ('SALES_ORDER', p_order_id, v_status, 'CANCELLED', p_reason, p_user_id);
    END cancel_order;

END pkg_sales_order;
/
-- database update on 2024-09-03
-- database update on 2024-06-12
