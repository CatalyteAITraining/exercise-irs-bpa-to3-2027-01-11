-- A clerk records a closed case about return R-1003 (return_id 3).
INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due)
    VALUES (3, 'missing schedule', 'closed', '2026-07-06', NULL, 0.00);
