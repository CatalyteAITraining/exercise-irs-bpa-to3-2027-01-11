-- A clerk records a case about return R-1003 (return_id 3), with its status still to be filled in.
INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due)
    VALUES (3, 'missing schedule', NULL, '2026-07-06', '2026-07-30', 0.00);
