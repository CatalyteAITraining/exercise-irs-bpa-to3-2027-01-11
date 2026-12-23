-- A clerk opens a case about return R-1001 (return_id 1) for an income mismatch.
INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due)
    VALUES (1, 'income mismatch', 'open', '2026-09-01', NULL, 1250.00);
