-- Supplied. The case desk's made-up rows. Already released, so do not change this file.
INSERT INTO taxpayer (taxpayer_ref, full_name, city) VALUES
    ('TP-0104', 'Avery Lin',   'Dayton'),
    ('TP-0117', 'Blake Ortiz', 'Toledo'),
    ('TP-0123', 'Casey Moore', 'Dayton'),
    ('TP-0131', 'Drew Sato',   'Akron');

INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on) VALUES
    ('R-1001', 1, 2025, '2026-04-10'),
    ('R-1002', 2, 2025, '2026-04-14'),
    ('R-1003', 1, 2024, '2025-04-11'),
    ('R-1004', 4, 2025, '2026-04-02'),
    ('R-1005', 3, 2025, '2026-04-10'),
    ('R-1006', 4, 2024, '2025-04-08');

ALTER TABLE tax_case ALTER COLUMN case_id RESTART WITH 1041;

INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due, referred_from) VALUES
    (2, 'late filing',     'closed',  '2026-05-04', '2026-06-18',    0.00, NULL),
    (1, 'income mismatch', 'open',    '2026-06-02', NULL,         1250.00, NULL),
    (1, 'late filing',     'on hold', '2026-06-09', NULL,          310.40, 1042),
    (3, 'missing form',    'open',    '2026-06-22', NULL,           90.00, NULL),
    (2, 'income mismatch', 'open',    '2026-07-06', NULL,         2400.00, 1041),
    (4, 'late filing',     'open',    '2026-07-13', NULL,           75.00, NULL),
    (4, 'missing form',    'closed',  '2026-07-13', '2026-08-03',  120.00, NULL),
    (2, 'missing form',    'on hold', '2026-07-20', NULL,          560.00, NULL),
    (2, 'math error',      'open',    '2026-08-24', NULL,          180.00, 1045);

INSERT INTO payment (case_id, paid_on, posted_on, amount) VALUES
    (1042, '2026-07-01', '2026-07-03', 400.00),
    (1042, '2026-08-01', NULL,         250.00),
    (1045, '2026-08-10', '2026-08-12', 300.00),
    (1046, '2026-08-17', NULL,          25.00),
    (1047, '2026-07-30', '2026-08-03',  60.00),
    (1042, '2026-09-01', NULL,         250.00);

INSERT INTO case_worker (worker_no, worker_name, office) VALUES
    ('W07', 'Robin Vale', 'Dayton'),
    ('W12', 'Kim Doyle',  'Toledo'),
    ('W15', 'Sam Akers',  'Akron');

INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) VALUES
    (1042, 'W07', '2026-06-03', 'lead'),
    (1042, 'W12', '2026-06-20', 'support'),
    (1043, 'W07', '2026-06-10', 'lead'),
    (1045, 'W12', '2026-07-07', 'lead'),
    (1046, 'W12', '2026-07-14', 'lead');

-- New this week: one more case worker, and three late-payment cases, 1050 to 1052.
INSERT INTO case_worker (worker_no, worker_name, office) VALUES
    ('W18', 'Lee Novak',  'Akron');

INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due, referred_from) VALUES
    (5, 'late payment',    'open',    '2026-07-27', NULL,            0.00, NULL),
    (6, 'late payment',    'open',    '2026-08-03', NULL,            0.00, NULL),
    (4, 'late payment',    'closed',  '2026-08-10', '2026-09-30',    0.00, NULL);

INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) VALUES
    (1050, 'W15', '2026-07-28', 'lead'),
    (1051, 'W07', '2026-08-04', 'lead'),
    (1052, 'W12', '2026-08-11', 'lead');
