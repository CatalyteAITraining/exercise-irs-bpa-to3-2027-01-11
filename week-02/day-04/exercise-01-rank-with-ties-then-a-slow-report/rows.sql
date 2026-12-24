-- Supplied. The case desk's rows for part 1. The course made them up. Do not change this file.
INSERT INTO taxpayer (taxpayer_ref, full_name, city) VALUES
    ('TP-0301', 'Lena Ives',   'Dayton'),
    ('TP-0308', 'Marco Hull',  'Toledo'),
    ('TP-0315', 'Nadia Frey',  'Akron'),
    ('TP-0322', 'Oscar Webb',  'Dayton'),
    ('TP-0329', 'Priya Lund',  'Toledo'),
    ('TP-0336', 'Rory Kemp',   'Akron');

INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on) VALUES
    ('R-3001', 1, 2025, '2026-02-20'),
    ('R-3002', 2, 2025, '2026-03-05'),
    ('R-3003', 3, 2025, '2026-03-19'),
    ('R-3004', 4, 2025, '2026-04-02'),
    ('R-3005', 5, 2025, '2026-04-09'),
    ('R-3006', 6, 2025, '2026-04-15');

ALTER TABLE tax_case ALTER COLUMN case_id RESTART WITH 1201;

INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due) VALUES
    (1, 'income mismatch', 'closed',  '2026-04-06', '2026-07-10',    0.00),
    (1, 'late filing',     'open',    '2026-04-06', NULL,         1900.00),
    (2, 'income mismatch', 'closed',  '2026-04-20', '2026-08-03',   75.00),
    (2, 'math error',      'closed',  '2026-04-20', '2026-09-14',    0.00),
    (2, 'missing form',    'closed',  '2026-04-27', '2026-06-29',    0.00),
    (3, 'income mismatch', 'closed',  '2026-05-04', '2026-08-21',   40.00),
    (3, 'math error',      'closed',  '2026-05-04', '2026-07-31',    0.00),
    (4, 'income mismatch', 'open',    '2026-05-18', NULL,          820.00),
    (4, 'late filing',     'closed',  '2026-05-18', '2026-06-12',    0.00),
    (4, 'missing form',    'closed',  '2026-06-01', '2026-09-01',   10.00),
    (5, 'late filing',     'closed',  '2026-06-08', '2026-09-08',    0.00),
    (5, 'income mismatch', 'on hold', '2026-06-08', NULL,          640.00),
    (6, 'late filing',     'closed',  '2026-06-15', '2026-09-21',    0.00),
    (6, 'math error',      'open',    '2026-06-15', NULL,          300.00);

INSERT INTO payment (case_id, paid_on, posted_on, amount) VALUES
    (1201, '2026-05-01', '2026-05-04', 300.00),
    (1201, '2026-06-01', '2026-06-03', 150.00),
    (1202, '2026-06-15', '2026-06-17', 900.00),
    (1203, '2026-07-20', '2026-07-22', 450.00),
    (1204, '2026-05-15', '2026-05-18',  80.00),
    (1204, '2026-06-15', '2026-06-17',  80.00),
    (1204, '2026-07-15', '2026-07-17',  80.00),
    (1204, '2026-08-14', '2026-08-18',  80.00),
    (1205, '2026-06-22', '2026-06-24', 200.00),
    (1206, '2026-08-10', '2026-08-12', 300.00),
    (1207, '2026-06-10', '2026-06-12', 100.00),
    (1207, '2026-07-10', '2026-07-14', 200.00),
    (1208, '2026-07-01', '2026-07-03', 500.00),
    (1210, '2026-08-25', NULL,         125.50),
    (1211, '2026-08-01', '2026-08-04',  60.25),
    (1211, '2026-09-01', '2026-09-03',  65.25),
    (1212, '2026-07-15', '2026-07-17',  75.00),
    (1213, '2026-09-10', '2026-09-14',  90.00),
    (1214, '2026-08-05', '2026-08-07',  50.00);

INSERT INTO case_worker (worker_no, worker_name, office) VALUES
    ('W03', 'Ada Penn',    'Dayton'),
    ('W08', 'Ben Ito',     'Toledo'),
    ('W11', 'Cleo Marsh',  'Akron'),
    ('W14', 'Dov Reese',   'Dayton'),
    ('W19', 'Elsa Grant',  'Toledo'),
    ('W22', 'Finn Ortega', 'Akron');

INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) VALUES
    (1201, 'W03', '2026-04-07', 'lead'),
    (1202, 'W03', '2026-04-07', 'lead'),
    (1203, 'W03', '2026-04-21', 'lead'),
    (1204, 'W08', '2026-04-21', 'lead'),
    (1205, 'W03', '2026-04-28', 'lead'),
    (1205, 'W11', '2026-05-12', 'support'),
    (1206, 'W08', '2026-05-05', 'lead'),
    (1207, 'W08', '2026-05-05', 'lead'),
    (1208, 'W11', '2026-05-19', 'lead'),
    (1208, 'W14', '2026-05-26', 'support'),
    (1209, 'W19', '2026-05-19', 'lead'),
    (1210, 'W22', '2026-06-02', 'lead'),
    (1211, 'W22', '2026-06-09', 'lead'),
    (1212, 'W19', '2026-06-09', 'lead'),
    (1213, 'W08', '2026-06-16', 'support'),
    (1213, 'W22', '2026-06-16', 'lead'),
    (1214, 'W14', '2026-06-16', 'lead');
