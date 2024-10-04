-- ============================================================================
-- PKG_INVENTORY: Ledger-backed stock movements, WAC valuation & reservations
-- ============================================================================
CREATE OR REPLACE PACKAGE pkg_inventory AS
    FUNCTION get_available_qty(p_warehouse_id IN NUMBER, p_item_id IN NUMBER) RETURN NUMBER;

    PROCEDURE post_movement(
        p_warehouse_id   IN NUMBER,
        p_item_id        IN NUMBER,
        p_batch_id       IN NUMBER,
        p_movement_type  IN VARCHAR2,
        p_qty_delta      IN NUMBER,
        p_unit_cost      IN NUMBER,
        p_ref_type       IN VARCHAR2,
        p_ref_id         IN NUMBER,
        p_notes          IN VARCHAR2,
        p_user_id        IN NUMBER
    );

    PROCEDURE reserve_stock(
        p_sales_order_id IN NUMBER,
        p_warehouse_id   IN NUMBER,
        p_item_id        IN NUMBER,
        p_qty            IN NUMBER,
        p_user_id        IN NUMBER
    );
END pkg_inventory;
/

CREATE OR REPLACE PACKAGE BODY pkg_inventory AS

    FUNCTION get_available_qty(p_warehouse_id IN NUMBER, p_item_id IN NUMBER) RETURN NUMBER IS
        v_avail NUMBER(14,4) := 0;
    BEGIN
        SELECT NVL(on_hand_qty - reserved_qty, 0)
          INTO v_avail
          FROM inventory_balances
         WHERE warehouse_id = p_warehouse_id
           AND item_id      = p_item_id;
        RETURN v_avail;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RETURN 0;
    END get_available_qty;

    PROCEDURE post_movement(
        p_warehouse_id   IN NUMBER,
        p_item_id        IN NUMBER,
        p_batch_id       IN NUMBER,
        p_movement_type  IN VARCHAR2,
        p_qty_delta      IN NUMBER,
        p_unit_cost      IN NUMBER,
        p_ref_type       IN VARCHAR2,
        p_ref_id         IN NUMBER,
        p_notes          IN VARCHAR2,
        p_user_id        IN NUMBER
    ) IS
        v_on_hand   NUMBER(14,4) := 0;
        v_reserved  NUMBER(14,4) := 0;
        v_avg_cost  NUMBER(15,4) := 0;
        v_new_cost  NUMBER(15,4) := 0;
        v_exists    NUMBER := 0;
    BEGIN
        IF p_qty_delta = 0 THEN
            RAISE_APPLICATION_ERROR(-20010, 'INVALID_MOVEMENT_QTY: Quantity delta cannot be zero');
        END IF;

        SELECT COUNT(*) INTO v_exists
          FROM inventory_balances
         WHERE warehouse_id = p_warehouse_id AND item_id = p_item_id;

        IF v_exists = 0 THEN
            IF p_qty_delta < 0 THEN
                RAISE_APPLICATION_ERROR(-20011, 'INSUFFICIENT_STOCK: No stock balance exists for item');
            END IF;
            INSERT INTO inventory_balances (warehouse_id, item_id, on_hand_qty, reserved_qty, avg_unit_cost)
            VALUES (p_warehouse_id, p_item_id, p_qty_delta, 0, NVL(p_unit_cost, 0));
        ELSE
            SELECT on_hand_qty, reserved_qty, avg_unit_cost
              INTO v_on_hand, v_reserved, v_avg_cost
              FROM inventory_balances
             WHERE warehouse_id = p_warehouse_id AND item_id = p_item_id
               FOR UPDATE;

            IF (v_on_hand + p_qty_delta) < 0 OR (v_on_hand + p_qty_delta) < v_reserved THEN
                RAISE_APPLICATION_ERROR(-20012, 'INSUFFICIENT_STOCK: Resulting stock cannot be negative or below reserved qty');
            END IF;

            IF p_qty_delta > 0 AND NVL(p_unit_cost, 0) > 0 THEN
                v_new_cost := ((v_on_hand * v_avg_cost) + (p_qty_delta * p_unit_cost)) / (v_on_hand + p_qty_delta);
            ELSE
                v_new_cost := v_avg_cost;
            END IF;

            UPDATE inventory_balances
               SET on_hand_qty   = v_on_hand + p_qty_delta,
                   avg_unit_cost = v_new_cost,
                   updated_at    = SYSTIMESTAMP
             WHERE warehouse_id  = p_warehouse_id
               AND item_id       = p_item_id;
        END IF;

        INSERT INTO stock_movements (
            warehouse_id, item_id, batch_id, movement_type, quantity_delta,
            unit_cost, reference_type, reference_id, notes, created_by
        ) VALUES (
            p_warehouse_id, p_item_id, p_batch_id, p_movement_type, p_qty_delta,
            NVL(p_unit_cost, v_avg_cost), p_ref_type, p_ref_id, p_notes, p_user_id
        );
    END post_movement;

    PROCEDURE reserve_stock(
        p_sales_order_id IN NUMBER,
        p_warehouse_id   IN NUMBER,
        p_item_id        IN NUMBER,
        p_qty            IN NUMBER,
        p_user_id        IN NUMBER
    ) IS
        v_avail NUMBER(14,4);
    BEGIN
        SELECT (on_hand_qty - reserved_qty)
          INTO v_avail
          FROM inventory_balances
         WHERE warehouse_id = p_warehouse_id
           AND item_id      = p_item_id
           FOR UPDATE;

        IF v_avail < p_qty THEN
            RAISE_APPLICATION_ERROR(-20013, 'INSUFFICIENT_AVAILABLE_STOCK: Available quantity is lower than requested reservation');
        END IF;

        UPDATE inventory_balances
           SET reserved_qty = reserved_qty + p_qty,
               updated_at   = SYSTIMESTAMP
         WHERE warehouse_id = p_warehouse_id
           AND item_id      = p_item_id;

        INSERT INTO stock_reservations (sales_order_id, warehouse_id, item_id, reserved_qty, created_by)
        VALUES (p_sales_order_id, p_warehouse_id, p_item_id, p_qty, p_user_id);
    END reserve_stock;

END pkg_inventory;
/
-- database update on 2024-06-06
-- database update on 2024-10-04
