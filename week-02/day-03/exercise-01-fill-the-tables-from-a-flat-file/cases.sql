-- Supplied. Taxpayers, returns and cases, already in the desk's tables. Do not change this file.
INSERT INTO taxpayer (taxpayer_ref, full_name, city) VALUES
    ('TP-0304', 'Wade Colby', 'Dayton'),
    ('TP-0311', 'Yara Benson', 'Toledo'),
    ('TP-0318', 'Zane Porter', 'Akron'),
    ('TP-0325', 'Abby Nash', 'Dayton'),
    ('TP-0332', 'Carl Dunn', 'Akron');

INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on) VALUES
    ('R-3001', 1, 2025, '2026-04-10'),
    ('R-3002', 2, 2025, '2026-04-14'),
    ('R-3003', 3, 2025, '2026-03-30'),
    ('R-3004', 4, 2025, '2026-04-15'),
    ('R-3005', 5, 2025, '2026-04-02');

ALTER TABLE tax_case ALTER COLUMN case_id RESTART WITH 1301;

INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due) VALUES
    (1, 'late filing',     'closed',  '2026-05-04', '2026-06-18',    0.00),
    (1, 'income mismatch', 'open',    '2026-06-02', NULL,         1250.00),
    (2, 'late filing',     'on hold', '2026-06-09', NULL,          310.40),
    (2, 'missing form',    'open',    '2026-06-15', NULL,          480.00),
    (2, 'income mismatch', 'open',    '2026-07-01', NULL,         2100.00),
    (3, 'math error',      'open',    '2026-07-08', NULL,           75.20),
    (3, 'missing form',    'on hold', '2026-07-20', NULL,         1620.00),
    (4, 'late filing',     'open',    '2026-08-03', NULL,         1640.00),
    (4, 'income mismatch', 'closed',  '2026-08-11', '2026-10-02',  640.00),
    (5, 'late filing',     'closed',  '2026-08-24', '2026-11-13',  120.00),
    (5, 'missing form',    'open',    '2026-09-07', NULL,          260.00),
    (4, 'math error',      'open',    '2026-09-21', NULL,         2050.00);
