-- Supplied. The case desk's rows for this exercise, all made up. Do not change this file.
INSERT INTO taxpayer (taxpayer_ref, full_name, city) VALUES
    ('TP-0204', 'Nora Pike',   'Dayton'),
    ('TP-0263', 'Vic Irons',   'Toledo'),
    ('TP-0219', 'Priya Shaw',  'Akron'),
    ('TP-0226', 'Quinn Abbot', 'Dayton'),
    ('TP-0232', 'Rosa Dell',   'Toledo'),
    ('TP-0240', 'Sean Frye',   'Akron'),
    ('TP-0247', 'Tara Goss',   'Dayton'),
    ('TP-0255', 'Uma Hale',    'Akron'),
    ('TP-0211', 'Omar Tate',   'Toledo');

INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on) VALUES
    ('R-2001', 1, 2025, '2026-03-12'),
    ('R-2002', 9, 2025, '2026-04-10'),
    ('R-2003', 9, 2024, '2025-04-11'),
    ('R-2004', 4, 2025, '2026-04-14'),
    ('R-2005', 5, 2025, '2026-02-27'),
    ('R-2006', 6, 2025, '2026-04-15'),
    ('R-2007', 6, 2024, '2025-04-02'),
    ('R-2008', 7, 2025, '2026-03-30'),
    ('R-2009', 8, 2025, '2026-04-08'),
    ('R-2010', 2, 2025, '2026-04-13'),
    ('R-2011', 2, 2024, '2025-03-21');

ALTER TABLE tax_case ALTER COLUMN case_id RESTART WITH 1101;

INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due) VALUES
    (1, 'income mismatch', 'open',    '2026-05-04', NULL,         1800.00),
    (1, 'late filing',     'closed',  '2026-05-04', '2026-06-22',    0.00),
    (2, 'income mismatch', 'open',    '2026-05-18', NULL,          400.00),
    (3, 'missing form',    'on hold', '2026-05-20', NULL,          300.00),
    (3, 'late filing',     'closed',  '2026-05-20', '2026-07-01',   90.00),
    (5, 'income mismatch', 'open',    '2026-06-01', NULL,         1150.00),
    (5, 'math error',      'closed',  '2026-06-01', '2026-06-30',   60.00),
    (6, 'income mismatch', 'open',    '2026-06-15', NULL,         2600.00),
    (8, 'missing form',    'on hold', '2026-07-06', NULL,         1500.00),
    (8, 'math error',      'open',    '2026-07-06', NULL,          610.00),
    (9, 'late filing',     'closed',  '2026-07-13', '2026-09-03',   30.00),
    (9, 'income mismatch', 'open',    '2026-07-20', NULL,          900.00),
    (9, 'missing form',    'on hold', '2026-08-03', NULL,         1200.00),
    (6, 'late filing',     'open',    '2026-08-10', NULL,          560.00);

INSERT INTO payment (case_id, paid_on, posted_on, amount) VALUES
    (1101, '2026-06-01', '2026-06-03', 300.00),
    (1101, '2026-07-01', '2026-07-03', 300.00),
    (1106, '2026-07-10', NULL,         200.00),
    (1108, '2026-07-15', '2026-07-17', 500.00),
    (1108, '2026-08-14', NULL,         700.00),
    (1111, '2026-08-20', '2026-08-24',  45.00),
    (1112, '2026-09-01', '2026-09-03', 100.00);

INSERT INTO case_worker (worker_no, worker_name, office) VALUES
    ('W02', 'Dana Cole',  'Dayton'),
    ('W05', 'Eli Park',   'Toledo'),
    ('W07', 'Robin Vale', 'Dayton'),
    ('W09', 'Fay Nolan',  'Akron'),
    ('W12', 'Kim Doyle',  'Toledo'),
    ('W16', 'Gus Orr',    'Akron'),
    ('W20', 'Hana Beck',  'Dayton');

INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) VALUES
    (1101, 'W02', '2026-05-05', 'lead'),
    (1101, 'W07', '2026-05-11', 'support'),
    (1102, 'W07', '2026-05-05', 'lead'),
    (1103, 'W05', '2026-05-19', 'lead'),
    (1103, 'W12', '2026-06-02', 'support'),
    (1104, 'W12', '2026-05-21', 'lead'),
    (1105, 'W12', '2026-05-21', 'lead'),
    (1106, 'W02', '2026-06-02', 'lead'),
    (1106, 'W07', '2026-06-09', 'support'),
    (1107, 'W09', '2026-06-02', 'lead'),
    (1108, 'W05', '2026-06-16', 'lead'),
    (1108, 'W09', '2026-06-16', 'support'),
    (1108, 'W12', '2026-07-01', 'support'),
    (1109, 'W16', '2026-07-07', 'lead'),
    (1111, 'W09', '2026-07-14', 'lead'),
    (1112, 'W02', '2026-07-21', 'lead'),
    (1113, 'W05', '2026-08-04', 'lead');

-- Case 1103 was referred from case 1101.
UPDATE tax_case SET referred_from = 1101 WHERE case_id = 1103;
