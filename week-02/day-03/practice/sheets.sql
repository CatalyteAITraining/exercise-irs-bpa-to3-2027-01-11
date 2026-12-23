-- Supplied, for the demos on loading. Two plain tables with no rules, each holding the lines of a sheet.
\set QUIET on
CREATE TABLE return_sheet (
    taxpayer_ref  text,
    full_name     text,
    city          text,
    return_no     text,
    tax_year      integer,
    filed_on      date
);
INSERT INTO return_sheet VALUES
    ('TP-0138', 'Emery Wall',  'Toledo', 'R-1021', 2025, '2026-04-08'),
    ('TP-0138', 'Emery Wall',  'Toledo', 'R-1022', 2024, '2025-04-09'),
    ('TP-0145', 'Finley Dorn', 'Dayton', 'R-1023', 2025, '2026-04-13');

CREATE TABLE payment_sheet (
    case_id  integer,
    paid_on  date,
    amount   numeric(12,2)
);
INSERT INTO payment_sheet VALUES
    (1042, '2026-09-01', 200.00),
    (1043, NULL,         NULL),
    (1045, '2026-09-03', 500.00),
    (1048, '2026-09-21',   0.00);
\echo Two sheets are ready: 3 returns and 4 payment lines.
