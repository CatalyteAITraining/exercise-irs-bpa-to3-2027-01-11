-- Supplied. Good rows: every one keeps the desk's rules, so your tables must accept them all.
-- Run it once, on tables that are still empty. Do not change this file.

INSERT INTO taxpayer (taxpayer_ref, full_name, city) VALUES ('TP-0104', 'Avery Lin', 'Dayton');
INSERT INTO taxpayer (taxpayer_ref, full_name, city) VALUES ('TP-0117', 'Blake Ortiz', 'Toledo');
INSERT INTO taxpayer (taxpayer_ref, full_name, city) VALUES ('TP-0123', 'Casey Moore', 'Dayton');

INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on) VALUES ('R-1001', 1, 2025, '2026-04-10');
INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on) VALUES ('R-1002', 2, 2025, '2026-04-14');
INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on) VALUES ('R-1003', 1, 2024, '2025-04-11');

-- The desk's case numbers go on from its spreadsheet, so the first generated number here is 1041.
ALTER TABLE tax_case ALTER COLUMN case_id RESTART WITH 1041;

INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due)
    VALUES (2, 'late filing', 'closed', '2026-05-04', '2026-06-18', 0.00);
INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due)
    VALUES (1, 'income mismatch', 'open', '2026-06-02', NULL, 1250.00);
INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due)
    VALUES (1, 'late filing', 'on hold', '2026-06-09', NULL, 310.40);

INSERT INTO payment (case_id, paid_on, posted_on, amount) VALUES (1042, '2026-07-01', '2026-07-03', 400.00);
INSERT INTO payment (case_id, paid_on, posted_on, amount) VALUES (1042, '2026-08-01', NULL, 250.00);

INSERT INTO case_worker (worker_no, worker_name, office) VALUES ('W07', 'Robin Vale', 'Dayton');
INSERT INTO case_worker (worker_no, worker_name, office) VALUES ('W12', 'Kim Doyle', 'Toledo');

INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) VALUES (1042, 'W07', '2026-06-03', 'lead');
INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) VALUES (1042, 'W12', '2026-06-20', 'support');
INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) VALUES (1043, 'W07', '2026-06-10', 'lead');

INSERT INTO examination_selection (return_id, selected_on, reason) VALUES (1, '2026-06-01', 'income mismatch');
