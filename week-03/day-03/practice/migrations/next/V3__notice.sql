CREATE TABLE notice (
    notice_id  integer GENERATED ALWAYS AS IDENTITY,
    return_id  integer NOT NULL,
    sent_on    date NOT NULL,
    subject    text NOT NULL,
    CONSTRAINT notice_pk PRIMARY KEY (notice_id),
    CONSTRAINT notice_is_about_a_return FOREIGN KEY (return_id) REFERENCES tax_return (return_id)
);
