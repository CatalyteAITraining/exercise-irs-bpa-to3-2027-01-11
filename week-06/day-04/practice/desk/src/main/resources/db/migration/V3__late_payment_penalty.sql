CREATE TABLE late_payment_penalty (
    penalty_id  integer GENERATED ALWAYS AS IDENTITY,
    case_id     integer NOT NULL,
    unpaid_tax  numeric(12,2) NOT NULL,
    due_on      date NOT NULL,
    paid_on     date NOT NULL,
    months      integer NOT NULL,
    amount      numeric(12,2) NOT NULL,
    CONSTRAINT late_payment_penalty_pk PRIMARY KEY (penalty_id),
    CONSTRAINT late_payment_penalty_once_per_case UNIQUE (case_id),
    CONSTRAINT late_payment_penalty_is_on_a_case FOREIGN KEY (case_id) REFERENCES tax_case (case_id),
    CONSTRAINT late_payment_penalty_paid_late CHECK (paid_on > due_on),
    CONSTRAINT late_payment_penalty_amount_positive CHECK (amount > 0)
);
