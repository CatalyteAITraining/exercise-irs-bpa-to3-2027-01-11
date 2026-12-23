-- The case desk's tables. Run this file on an empty database.
-- taxpayer, tax_return and case_worker are given. tax_case is begun. You finish it, and write the rest under it.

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

CREATE TABLE case_worker (
    worker_no    text NOT NULL,
    worker_name  text NOT NULL,
    office       text NOT NULL,
    CONSTRAINT case_worker_pk PRIMARY KEY (worker_no)
);

-- Begun: this table still accepts bad rows.
CREATE TABLE tax_case (
    case_id      integer GENERATED ALWAYS AS IDENTITY,
    issue        text,
    status       text,
    opened_on    date,
    closed_on    date,
    balance_due  numeric(12,2),
    CONSTRAINT tax_case_pk PRIMARY KEY (case_id)
);
