-- Step 5. Three changes. For 2 and 3, predict the count, then try your condition in a SELECT first.

-- 1. Case 1304 is assigned to W18 as lead, on 2026-12-01.
INSERT INTO case_assignment (case_id, worker_no, assigned_on, role)
VALUES (1304, 'W18', '2026-12-01', 'lead');

-- 2. Case 1306 is closed, on 2026-12-02.
SELECT case_id, status, closed_on FROM tax_case WHERE case_id = 1306;
UPDATE tax_case
SET status = 'closed', closed_on = '2026-12-02'
WHERE case_id = 1306;

-- 3. W21 was never on case 1307. That assignment is a mistake.
SELECT * FROM case_assignment WHERE case_id = 1307 AND worker_no = 'W21';
DELETE FROM case_assignment
WHERE case_id = 1307 AND worker_no = 'W21';
