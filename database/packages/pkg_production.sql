-- ============================================================================
-- PKG_PRODUCTION: Material readiness gate, release & WIP operation tracking
-- ============================================================================
CREATE OR REPLACE PACKAGE pkg_production AS
    PROCEDURE release_order(
        p_production_order_id IN NUMBER,
        p_override_flag       IN CHAR DEFAULT 'N',
        p_user_id             IN NUMBER
    );

    PROCEDURE record_operation_progress(
        p_operation_id IN NUMBER,
        p_completed    IN NUMBER,
        p_rejected     IN NUMBER,
        p_labor_hours  IN NUMBER,
        p_user_id      IN NUMBER
    );
END pkg_production;
/

CREATE OR REPLACE PACKAGE BODY pkg_production AS

    PROCEDURE release_order(
        p_production_order_id IN NUMBER,
        p_override_flag       IN CHAR DEFAULT 'N',
        p_user_id             IN NUMBER
    ) IS
        v_status       production_orders.status%TYPE;
        v_style_id     NUMBER;
        v_planned_qty  NUMBER(12,2);
        v_so_id        NUMBER;
        v_short_count  NUMBER := 0;
    BEGIN
        SELECT po.status, po.product_style_id, po.planned_qty, sol.order_id
          INTO v_status, v_style_id, v_planned_qty, v_so_id
          FROM production_orders po
          JOIN sales_order_lines sol ON sol.order_line_id = po.sales_order_line_id
         WHERE po.production_order_id = p_production_order_id
           FOR UPDATE;

        IF v_status <> 'PLANNED' THEN
            RAISE_APPLICATION_ERROR(-20020, 'INVALID_PROD_STATE: Only PLANNED production orders can be released');
        END IF;

        IF p_override_flag <> 'Y' THEN
            SELECT COUNT(*)
              INTO v_short_count
              FROM bills_of_materials bom
              JOIN bom_lines bl ON bl.bom_id = bom.bom_id
             WHERE bom.product_style_id = v_style_id
               AND bom.is_active = 'Y'
               AND (
                   NVL((SELECT SUM(ib.on_hand_qty) FROM inventory_balances ib WHERE ib.item_id = bl.item_id), 0)
                   < (v_planned_qty * bl.qty_per_garment * (1 + bl.wastage_pct / 100))
               );

            IF v_short_count > 0 THEN
                RAISE_APPLICATION_ERROR(-20021, 'INSUFFICIENT_MATERIAL: Required BOM materials are unavailable for release');
            END IF;
        END IF;

        UPDATE production_orders
           SET status            = 'RELEASED',
               material_override = p_override_flag,
               updated_at        = SYSTIMESTAMP,
               updated_by        = p_user_id
         WHERE production_order_id = p_production_order_id;

        UPDATE sales_orders
           SET status     = 'IN_PRODUCTION',
               updated_at = SYSTIMESTAMP,
               updated_by = p_user_id
         WHERE order_id   = v_so_id
           AND status     = 'CONFIRMED';

        INSERT INTO audit_logs (entity_name, entity_id, action_name, details, performed_by)
        VALUES ('PRODUCTION_ORDER', p_production_order_id, 'RELEASE', 'Override=' || p_override_flag, p_user_id);
    END release_order;

    PROCEDURE record_operation_progress(
        p_operation_id IN NUMBER,
        p_completed    IN NUMBER,
        p_rejected     IN NUMBER,
        p_labor_hours  IN NUMBER,
        p_user_id      IN NUMBER
    ) IS
        v_prod_id      NUMBER;
        v_op_code      VARCHAR2(30);
        v_planned_qty  NUMBER(12,2);
        v_new_comp     NUMBER(12,2);
    BEGIN
        SELECT production_order_id, operation_code, planned_qty, completed_qty + p_completed
          INTO v_prod_id, v_op_code, v_planned_qty, v_new_comp
          FROM production_operations
         WHERE operation_id = p_operation_id
           FOR UPDATE;

        UPDATE production_operations
           SET completed_qty      = completed_qty + p_completed,
               rejected_qty       = rejected_qty + NVL(p_rejected, 0),
               actual_labor_hours = actual_labor_hours + NVL(p_labor_hours, 0),
               status             = CASE WHEN (completed_qty + p_completed) >= planned_qty THEN 'COMPLETED' ELSE 'IN_PROGRESS' END,
               updated_at         = SYSTIMESTAMP
         WHERE operation_id       = p_operation_id;

        UPDATE production_orders
           SET status            = CASE WHEN v_op_code = 'PACKING' AND v_new_comp >= planned_qty THEN 'COMPLETED' ELSE 'IN_PROGRESS' END,
               actual_start_date = NVL(actual_start_date, TRUNC(SYSDATE)),
               actual_end_date   = CASE WHEN v_op_code = 'PACKING' AND v_new_comp >= planned_qty THEN TRUNC(SYSDATE) ELSE actual_end_date END,
               completed_qty     = CASE WHEN v_op_code = 'PACKING' THEN v_new_comp ELSE completed_qty END,
               rejected_qty      = rejected_qty + NVL(p_rejected, 0),
               updated_at        = SYSTIMESTAMP,
               updated_by        = p_user_id
         WHERE production_order_id = v_prod_id;
    END record_operation_progress;

END pkg_production;
/
-- database update on 2024-08-05
-- database update on 2024-09-12
