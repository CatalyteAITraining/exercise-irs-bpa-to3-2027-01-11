-- Letters the desk sends about a return. One rule on each line that starts with CONSTRAINT.
CREATE TABLE notice (
    notice_no   text NOT NULL,
    return_no   text NOT NULL,
    kind        text NOT NULL,
    amount_due  numeric(12,2) NOT NULL,
    sent_on     date NOT NULL,
    replied_on  date,
    reply       text,
    CONSTRAINT notice_pk PRIMARY KEY (notice_no),
    CONSTRAINT notice_one_per_kind UNIQUE (return_no, kind),
    CONSTRAINT notice_amount_not_negative CHECK (amount_due >= 0),
    CONSTRAINT notice_reply_and_date_together CHECK (
        (replied_on IS NULL AND reply IS NULL)
        OR (replied_on IS NOT NULL AND reply IS NOT NULL))
);

INSERT INTO notice (notice_no, return_no, kind, amount_due, sent_on, replied_on, reply)
    VALUES ('N-301', 'R-1001', 'balance due', 1250.00, '2026-06-05', NULL, NULL);
