-- Finished early, 2. The load that hides a bad line. Never use it for the desk.
-- Step 2. The case workers: one row for each worker in case_sheet.
INSERT INTO case_worker (worker_no, worker_name, office)
SELECT DISTINCT worker_no, worker_name, office
FROM case_sheet
WHERE worker_no IS NOT NULL
ON CONFLICT DO NOTHING;

-- Step 3. The assignments: one row for each line in case_sheet that has one.
INSERT INTO case_assignment (case_id, worker_no, assigned_on, role)
SELECT case_id, worker_no, assigned_on, role
FROM case_sheet
WHERE worker_no IS NOT NULL
   OR assigned_on IS NOT NULL
   OR role IS NOT NULL;
