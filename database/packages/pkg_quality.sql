-- ============================================================================
-- PKG_QUALITY: Inspection recording, defect rate calculation & NCR/CAPA
-- ============================================================================
CREATE OR REPLACE PACKAGE pkg_quality AS
    FUNCTION calc_defect_rate(p_inspected IN NUMBER, p_defective IN NUMBER) RETURN NUMBER;

    PROCEDURE record_inspection(
        p_production_order_id IN NUMBER,
        p_inspector_id        IN NUMBER,
        p_stage               IN VARCHAR2,
        p_inspected_qty       IN NUMBER,
        p_defective_qty       IN NUMBER,
        p_defect_category     IN VARCHAR2,
        p_notes               IN VARCHAR2,
        p_inspection_id       OUT NUMBER
    );

    PROCEDURE close_ncr(p_ncr_id IN NUMBER, p_user_id IN NUMBER);
END pkg_quality;
/

CREATE OR REPLACE PACKAGE BODY pkg_quality AS

    FUNCTION calc_defect_rate(p_inspected IN NUMBER, p_defective IN NUMBER) RETURN NUMBER IS
    BEGIN
        IF NVL(p_inspected, 0) <= 0 THEN
            RETURN 0;
        END IF;
        RETURN ROUND((p_defective / p_inspected) * 100, 2);
    END calc_defect_rate;

    PROCEDURE record_inspection(
        p_production_order_id IN NUMBER,
        p_inspector_id        IN NUMBER,
        p_stage               IN VARCHAR2,
        p_inspected_qty       IN NUMBER,
        p_defective_qty       IN NUMBER,
        p_defect_category     IN VARCHAR2,
        p_notes               IN VARCHAR2,
        p_inspection_id       OUT NUMBER
    ) IS
        v_rate   NUMBER(6,2);
        v_result VARCHAR2(15);
    BEGIN
        v_rate := calc_defect_rate(p_inspected_qty, p_defective_qty);
        v_result := CASE WHEN v_rate > 2.50 THEN 'FAILED' ELSE 'PASSED' END;

        INSERT INTO quality_inspections (
            inspection_number, production_order_id, inspector_id, stage,
            inspected_qty, defective_qty, defect_rate_pct, result, notes
        ) VALUES (
            'QI-' || TO_CHAR(SYSTIMESTAMP, 'YYYYMMDDHH24MISSFF3'),
            p_production_order_id, p_inspector_id, p_stage,
            p_inspected_qty, p_defective_qty, v_rate, v_result, p_notes
        ) RETURNING inspection_id INTO p_inspection_id;

        IF p_defective_qty > 0 AND p_defect_category IS NOT NULL THEN
            INSERT INTO quality_defects (inspection_id, defect_category, defect_count, severity)
            VALUES (
                p_inspection_id,
                p_defect_category,
                p_defective_qty,
                CASE WHEN v_rate > 5.0 THEN 'MAJOR' ELSE 'MINOR' END
            );
        END IF;

        IF v_result = 'FAILED' THEN
            INSERT INTO ncr_records (
                ncr_number, inspection_id, severity, root_cause, corrective_action, created_by
            ) VALUES (
                'NCR-' || TO_CHAR(SYSTIMESTAMP, 'YYYYMMDDHH24MISSFF3'),
                p_inspection_id,
                CASE WHEN v_rate > 5.0 THEN 'MAJOR' ELSE 'MINOR' END,
                'Pending investigation for ' || NVL(p_defect_category, 'DEFECT'),
                'Segregate affected lot and re-inspect line output',
                p_inspector_id
            );
        END IF;
    END record_inspection;

    PROCEDURE close_ncr(p_ncr_id IN NUMBER, p_user_id IN NUMBER) IS
        v_status ncr_records.status%TYPE;
    BEGIN
        SELECT status INTO v_status FROM ncr_records WHERE ncr_id = p_ncr_id FOR UPDATE;
        IF v_status = 'CLOSED' THEN
            RAISE_APPLICATION_ERROR(-20030, 'NCR_ALREADY_CLOSED: NCR is already closed');
        END IF;

        UPDATE ncr_records
           SET status    = 'CLOSED',
               closed_by = p_user_id,
               closed_at = SYSTIMESTAMP
         WHERE ncr_id    = p_ncr_id;
    END close_ncr;

END pkg_quality;
/
