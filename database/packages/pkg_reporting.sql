-- ============================================================================
-- PKG_REPORTING: Ref Cursors for Executive KPIs and Operational Dashboards
-- ============================================================================
CREATE OR REPLACE PACKAGE pkg_reporting AS
    PROCEDURE get_executive_kpis(p_cursor OUT SYS_REFCURSOR);
    PROCEDURE get_order_profitability(p_order_id IN NUMBER DEFAULT NULL, p_cursor OUT SYS_REFCURSOR);
    PROCEDURE get_line_defect_summary(p_cursor OUT SYS_REFCURSOR);
END pkg_reporting;
/

CREATE OR REPLACE PACKAGE BODY pkg_reporting AS

    PROCEDURE get_executive_kpis(p_cursor OUT SYS_REFCURSOR) IS
    BEGIN
        OPEN p_cursor FOR
            SELECT * FROM v_executive_kpis;
    END get_executive_kpis;

    PROCEDURE get_order_profitability(p_order_id IN NUMBER DEFAULT NULL, p_cursor OUT SYS_REFCURSOR) IS
    BEGIN
        OPEN p_cursor FOR
            SELECT *
              FROM v_order_profitability
             WHERE (p_order_id IS NULL OR order_id = p_order_id)
             ORDER BY order_id DESC;
    END get_order_profitability;

    PROCEDURE get_line_defect_summary(p_cursor OUT SYS_REFCURSOR) IS
    BEGIN
        OPEN p_cursor FOR
            SELECT *
              FROM v_quality_line_defects
             ORDER BY defect_rate_pct DESC;
    END get_line_defect_summary;

END pkg_reporting;
/
-- database update on 2024-09-10
