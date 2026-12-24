-- Finished early, 1. W18's row stays, so the desk still sees who had the case first.
INSERT INTO case_assignment (case_id, worker_no, assigned_on, role)
VALUES (1311, 'W15', '2026-12-03', 'lead');

-- The other way keeps no history: it writes W15 over W18.
-- UPDATE case_assignment SET worker_no = 'W15', assigned_on = '2026-12-03'
-- WHERE case_id = 1311 AND worker_no = 'W18';
