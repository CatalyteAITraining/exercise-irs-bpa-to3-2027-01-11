-- Supplied. The case desk's tables, with their rules. Already released, so do not change this file.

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

CREATE TABLE tax_case (
    case_id        integer GENERATED ALWAYS AS IDENTITY,
    return_id      integer NOT NULL,
    issue          text NOT NULL,
    status         text NOT NULL,
    opened_on      date NOT NULL,
    closed_on      date,
    balance_due    numeric(12,2) NOT NULL,
    referred_from  integer,    -- the case this one was referred from; empty for most cases
    CONSTRAINT tax_case_pk PRIMARY KEY (case_id),
    CONSTRAINT tax_case_is_about_a_return FOREIGN KEY (return_id) REFERENCES tax_return (return_id),
    CONSTRAINT tax_case_one_per_issue UNIQUE (return_id, issue),
    CONSTRAINT tax_case_status_known CHECK (status IN ('open', 'on hold', 'closed')),
    CONSTRAINT tax_case_closing_date_only_when_closed CHECK (
        (status = 'closed' AND closed_on IS NOT NULL)
        OR (status <> 'closed' AND closed_on IS NULL)),
    CONSTRAINT tax_case_referred_from_a_case FOREIGN KEY (referred_from) REFERENCES tax_case (case_id)
);

CREATE TABLE payment (
    payment_id  integer GENERATED ALWAYS AS IDENTITY,
    case_id     integer NOT NULL,
    paid_on     date NOT NULL,
    posted_on   date,
    amount      numeric(12,2) NOT NULL,
    CONSTRAINT payment_pk PRIMARY KEY (payment_id),
    CONSTRAINT payment_is_on_a_case FOREIGN KEY (case_id) REFERENCES tax_case (case_id),
    CONSTRAINT payment_amount_positive CHECK (amount > 0)
);

CREATE TABLE case_assignment (
    case_id      integer NOT NULL,
    worker_no    text NOT NULL,
    assigned_on  date NOT NULL,
    role         text NOT NULL,
    CONSTRAINT case_assignment_once_per_worker PRIMARY KEY (case_id, worker_no),
    CONSTRAINT case_assignment_is_on_a_case FOREIGN KEY (case_id) REFERENCES tax_case (case_id),
    CONSTRAINT case_assignment_is_for_a_worker FOREIGN KEY (worker_no) REFERENCES case_worker (worker_no)
);

CREATE TABLE examination_selection (
    return_id    integer NOT NULL,
    selected_on  date NOT NULL,
    reason       text NOT NULL,
    CONSTRAINT examination_selection_once_per_return PRIMARY KEY (return_id),
    CONSTRAINT examination_selection_is_of_a_return FOREIGN KEY (return_id) REFERENCES tax_return (return_id)
);

CREATE TABLE case_note (
    note_id    integer GENERATED ALWAYS AS IDENTITY,
    case_id    integer NOT NULL,
    worker_no  text NOT NULL,
    note       text NOT NULL,
    noted_on   date NOT NULL DEFAULT CURRENT_DATE,
    CONSTRAINT case_note_pk PRIMARY KEY (note_id),
    CONSTRAINT case_note_is_on_a_case FOREIGN KEY (case_id) REFERENCES tax_case (case_id),
    CONSTRAINT case_note_is_by_a_worker FOREIGN KEY (worker_no) REFERENCES case_worker (worker_no),
    CONSTRAINT case_note_not_blank CHECK (btrim(note) <> '')
);
