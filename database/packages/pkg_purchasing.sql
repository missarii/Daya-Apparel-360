-- ============================================================================
-- PKG_PURCHASING: MRP shortage requisitions, PO approval & Goods Receipt
-- ============================================================================
CREATE OR REPLACE PACKAGE pkg_purchasing AS
    PROCEDURE generate_mrp_requisitions(p_sales_order_id IN NUMBER, p_user_id IN NUMBER);
    PROCEDURE approve_po(p_po_id IN NUMBER, p_user_id IN NUMBER);
    PROCEDURE post_goods_receipt(
        p_po_line_id   IN NUMBER,
        p_warehouse_id IN NUMBER,
        p_received_qty IN NUMBER,
        p_batch_number IN VARCHAR2,
        p_barcode      IN VARCHAR2,
        p_user_id      IN NUMBER
    );
END pkg_purchasing;
/

CREATE OR REPLACE PACKAGE BODY pkg_purchasing AS

    PROCEDURE generate_mrp_requisitions(p_sales_order_id IN NUMBER, p_user_id IN NUMBER) IS
        v_req_date DATE;
        v_seq      NUMBER := 1;
    BEGIN
        SELECT required_delivery_date - 21
          INTO v_req_date
          FROM sales_orders
         WHERE order_id = p_sales_order_id;

        FOR rec IN (
            SELECT
                bl.item_id,
                ROUND(SUM(sol.quantity * bl.qty_per_garment * (1 + bl.wastage_pct / 100)), 4) AS gross_qty,
                NVL((SELECT SUM(ib.on_hand_qty - ib.reserved_qty)
                       FROM inventory_balances ib
                      WHERE ib.item_id = bl.item_id), 0) AS avail_qty
            FROM sales_order_lines sol
            JOIN bills_of_materials bom ON bom.product_style_id = sol.product_style_id AND bom.is_active = 'Y'
            JOIN bom_lines bl ON bl.bom_id = bom.bom_id
            WHERE sol.order_id = p_sales_order_id
            GROUP BY bl.item_id
        ) LOOP
            IF rec.gross_qty > rec.avail_qty THEN
                INSERT INTO purchase_requisitions (
                    req_number, sales_order_id, item_id, required_qty, required_date, created_by
                ) VALUES (
                    'PR-' || TO_CHAR(SYSDATE, 'YYYYMMDD') || '-' || p_sales_order_id || '-' || v_seq,
                    p_sales_order_id,
                    rec.item_id,
                    rec.gross_qty - rec.avail_qty,
                    GREATEST(TRUNC(SYSDATE), v_req_date),
                    p_user_id
                );
                v_seq := v_seq + 1;
            END IF;
        END LOOP;
    END generate_mrp_requisitions;

    PROCEDURE approve_po(p_po_id IN NUMBER, p_user_id IN NUMBER) IS
        v_status purchase_orders.status%TYPE;
    BEGIN
        SELECT status INTO v_status FROM purchase_orders WHERE po_id = p_po_id FOR UPDATE;
        IF v_status NOT IN ('DRAFT', 'PENDING_APPROVAL') THEN
            RAISE_APPLICATION_ERROR(-20015, 'INVALID_PO_STATE: Purchase order cannot be approved from current status');
        END IF;

        UPDATE purchase_orders
           SET status      = 'APPROVED',
               approved_by = p_user_id,
               approved_at = SYSTIMESTAMP
         WHERE po_id       = p_po_id;

        INSERT INTO status_history (entity_name, entity_id, old_status, new_status, reason, changed_by)
        VALUES ('PURCHASE_ORDER', p_po_id, v_status, 'APPROVED', 'Approved via PKG_PURCHASING', p_user_id);
    END approve_po;

    PROCEDURE post_goods_receipt(
        p_po_line_id   IN NUMBER,
        p_warehouse_id IN NUMBER,
        p_received_qty IN NUMBER,
        p_batch_number IN VARCHAR2,
        p_barcode      IN VARCHAR2,
        p_user_id      IN NUMBER
    ) IS
        v_po_id       NUMBER;
        v_supplier_id NUMBER;
        v_item_id     NUMBER;
        v_unit_cost   NUMBER(15,4);
        v_ordered     NUMBER(14,4);
        v_received    NUMBER(14,4);
        v_po_status   VARCHAR2(25);
        v_batch_id    NUMBER;
        v_open_lines  NUMBER;
    BEGIN
        SELECT pol.po_id, po.supplier_id, po.status, pol.item_id, pol.unit_cost, pol.ordered_qty, pol.received_qty
          INTO v_po_id, v_supplier_id, v_po_status, v_item_id, v_unit_cost, v_ordered, v_received
          FROM purchase_order_lines pol
          JOIN purchase_orders po ON po.po_id = pol.po_id
         WHERE pol.po_line_id = p_po_line_id
           FOR UPDATE;

        IF v_po_status NOT IN ('APPROVED', 'PARTIALLY_RECEIVED') THEN
            RAISE_APPLICATION_ERROR(-20016, 'INVALID_PO_STATE: PO must be APPROVED before receiving goods');
        END IF;

        IF (v_received + p_received_qty) > v_ordered THEN
            RAISE_APPLICATION_ERROR(-20017, 'OVER_RECEIPT: Received quantity exceeds ordered quantity');
        END IF;

        INSERT INTO material_batches (item_id, batch_number, barcode, supplier_id)
        VALUES (v_item_id, p_batch_number, p_barcode, v_supplier_id)
        RETURNING batch_id INTO v_batch_id;

        UPDATE purchase_order_lines
           SET received_qty = received_qty + p_received_qty
         WHERE po_line_id   = p_po_line_id;

        pkg_inventory.post_movement(
            p_warehouse_id  => p_warehouse_id,
            p_item_id       => v_item_id,
            p_batch_id      => v_batch_id,
            p_movement_type => 'GOODS_RECEIPT',
            p_qty_delta     => p_received_qty,
            p_unit_cost     => v_unit_cost,
            p_ref_type      => 'PURCHASE_ORDER',
            p_ref_id        => v_po_id,
            p_notes         => 'Batch ' || p_batch_number,
            p_user_id       => p_user_id
        );

        SELECT COUNT(*) INTO v_open_lines
          FROM purchase_order_lines
         WHERE po_id = v_po_id AND received_qty < ordered_qty;

        UPDATE purchase_orders
           SET status = CASE WHEN v_open_lines = 0 THEN 'RECEIVED' ELSE 'PARTIALLY_RECEIVED' END
         WHERE po_id  = v_po_id;
    END post_goods_receipt;

END pkg_purchasing;
/
-- database update on 2024-04-22
-- database update on 2024-04-25
