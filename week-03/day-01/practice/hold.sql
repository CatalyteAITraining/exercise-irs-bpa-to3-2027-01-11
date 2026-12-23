-- Puts one case on hold.
DROP PROCEDURE IF EXISTS put_on_hold;

CREATE PROCEDURE put_on_hold(p_case_id integer)
LANGUAGE plpgsql
AS $$
DECLARE
    v_changed integer;
BEGIN
    UPDATE tax_case
    SET status = 'on hold'
    WHERE case_id = p_case_id;

    GET DIAGNOSTICS v_changed = ROW_COUNT;

    IF v_changed = 0 THEN
        RAISE EXCEPTION 'Case % does not exist.', p_case_id;
    END IF;

    RAISE NOTICE 'Cases put on hold: %', v_changed;
END;
$$;
