-- ============================================================================
-- PKG_EXPORT: Shipment dispatch & Sales Order completion
-- ============================================================================
CREATE OR REPLACE PACKAGE pkg_export AS
    PROCEDURE dispatch_shipment(p_shipment_id IN NUMBER, p_user_id IN NUMBER);
END pkg_export;
/

CREATE OR REPLACE PACKAGE BODY pkg_export AS

    PROCEDURE dispatch_shipment(p_shipment_id IN NUMBER, p_user_id IN NUMBER) IS
        v_so_id     NUMBER;
        v_status    shipments.status%TYPE;
        v_ordered   NUMBER(12,2);
        v_shipped   NUMBER(12,2);
    BEGIN
        SELECT sales_order_id, status
          INTO v_so_id, v_status
          FROM shipments
         WHERE shipment_id = p_shipment_id
           FOR UPDATE;

        IF v_status NOT IN ('PLANNED', 'BOOKED') THEN
            RAISE_APPLICATION_ERROR(-20050, 'INVALID_SHIPMENT_STATE: Shipment already dispatched or delivered');
        END IF;

        UPDATE shipments
           SET status          = 'DISPATCHED',
               actual_dispatch = TRUNC(SYSDATE)
         WHERE shipment_id     = p_shipment_id;

        SELECT NVL(SUM(quantity), 0) INTO v_ordered FROM sales_order_lines WHERE order_id = v_so_id;
        SELECT NVL(SUM(sl.shipped_qty), 0)
          INTO v_shipped
          FROM shipment_lines sl
          JOIN shipments s ON s.shipment_id = sl.shipment_id
         WHERE s.sales_order_id = v_so_id
           AND s.status IN ('DISPATCHED', 'DELIVERED');

        IF v_shipped >= v_ordered THEN
            UPDATE sales_orders
               SET status     = 'COMPLETED',
                   updated_at = SYSTIMESTAMP,
                   updated_by = p_user_id
             WHERE order_id   = v_so_id;

            INSERT INTO status_history (entity_name, entity_id, old_status, new_status, reason, changed_by)
            VALUES ('SALES_ORDER', v_so_id, 'IN_PRODUCTION', 'COMPLETED', 'Full shipment dispatched', p_user_id);
        END IF;
    END dispatch_shipment;

END pkg_export;
/
-- database update on 2024-05-13
-- database update on 2024-06-17
-- database update on 2024-07-12
-- database update on 2024-09-25
-- database update on 2024-05-07
