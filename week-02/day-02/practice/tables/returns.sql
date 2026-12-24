-- Two tables: each return belongs to one taxpayer.
CREATE TABLE taxpayer (
    taxpayer_id   integer GENERATED ALWAYS AS IDENTITY,
    taxpayer_ref  text NOT NULL,
    full_name     text NOT NULL,
    city          text NOT NULL,
    CONSTRAINT taxpayer_pk PRIMARY KEY (taxpayer_id),
    CONSTRAINT taxpayer_ref_unique UNIQUE (taxpayer_ref)
);

CREATE TABLE tax_return (
    return_id    integer GENERATED ALWAYS AS IDENTITY,
    return_no    text NOT NULL,
    taxpayer_id  integer NOT NULL,
    tax_year     integer NOT NULL,
    filed_on     date NOT NULL,
    CONSTRAINT tax_return_pk PRIMARY KEY (return_id),
    CONSTRAINT tax_return_no_unique UNIQUE (return_no),
    CONSTRAINT tax_return_belongs_to_taxpayer FOREIGN KEY (taxpayer_id) REFERENCES taxpayer (taxpayer_id)
);

INSERT INTO taxpayer (taxpayer_ref, full_name, city) VALUES ('TP-0104', 'Avery Lin', 'Dayton');
INSERT INTO taxpayer (taxpayer_ref, full_name, city) VALUES ('TP-0117', 'Blake Ortiz', 'Toledo');
INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on) VALUES ('R-1001', 1, 2025, '2026-04-10');
INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on) VALUES ('R-1003', 1, 2024, '2025-04-11');
