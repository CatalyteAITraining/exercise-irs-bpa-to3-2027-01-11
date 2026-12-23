-- Run after returns.sql. Two more relationships, in tables used only on this page of the course.

-- Several representatives may act for a taxpayer, and each may act for several taxpayers.
CREATE TABLE representative (
    representative_no  text NOT NULL,
    firm               text NOT NULL,
    CONSTRAINT representative_pk PRIMARY KEY (representative_no)
);

CREATE TABLE representation (
    taxpayer_id        integer NOT NULL,
    representative_no  text NOT NULL,
    signed_on          date NOT NULL,
    CONSTRAINT representation_once_per_pair PRIMARY KEY (taxpayer_id, representative_no),
    CONSTRAINT representation_is_for_a_taxpayer FOREIGN KEY (taxpayer_id) REFERENCES taxpayer (taxpayer_id),
    CONSTRAINT representation_is_by_a_representative FOREIGN KEY (representative_no) REFERENCES representative (representative_no)
);

-- A return has at most one extension of its filing date.
CREATE TABLE filing_extension (
    return_id  integer NOT NULL,
    new_date   date NOT NULL,
    CONSTRAINT filing_extension_once_per_return PRIMARY KEY (return_id),
    CONSTRAINT filing_extension_is_of_a_return FOREIGN KEY (return_id) REFERENCES tax_return (return_id)
);

INSERT INTO filing_extension (return_id, new_date) VALUES (1, '2026-10-15');
