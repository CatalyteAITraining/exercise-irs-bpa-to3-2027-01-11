-- Part 2. The procedure close_case: closes one case, or stops with an error.

-- This line is given, so that you can run the file again after a change.
DROP PROCEDURE IF EXISTS close_case;

CREATE PROCEDURE close_case(p_case_id integer, p_closed_on date)
LANGUAGE plpgsql
AS $$
DECLARE
    v_changed integer;
BEGIN
    UPDATE tax_case
    SET status = 'closed', closed_on = p_closed_on
    WHERE case_id = p_case_id
      AND status = 'open'
      AND balance_due = 0;

    GET DIAGNOSTICS v_changed = ROW_COUNT;

    IF v_changed = 0 THEN
        RAISE EXCEPTION 'Case % was not closed. It must exist, be open and owe nothing.', p_case_id;
    END IF;
END;
$$;
