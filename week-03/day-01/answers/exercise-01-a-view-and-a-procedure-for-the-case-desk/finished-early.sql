-- "Finished early?", step 1: closes every open case of one tax year that owes nothing, and says how many.
DROP PROCEDURE IF EXISTS close_paid_cases;

CREATE PROCEDURE close_paid_cases(p_tax_year integer, p_closed_on date)
LANGUAGE plpgsql
AS $$
DECLARE
    v_changed integer;
BEGIN
    UPDATE tax_case
    SET status = 'closed', closed_on = p_closed_on
    WHERE status = 'open'
      AND balance_due = 0
      AND return_id IN (SELECT return_id FROM tax_return WHERE tax_year = p_tax_year);

    GET DIAGNOSTICS v_changed = ROW_COUNT;

    RAISE NOTICE 'Cases closed: %', v_changed;
END;
$$;
