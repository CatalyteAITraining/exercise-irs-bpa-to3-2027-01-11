-- One planned call for each case. Already released, so do not change this file.
CREATE TABLE callback (
    case_id    integer NOT NULL,
    worker_no  text NOT NULL,
    call_on    date NOT NULL,
    note       text NOT NULL,
    CONSTRAINT callback_one_per_case PRIMARY KEY (case_id),
    CONSTRAINT callback_is_on_a_case FOREIGN KEY (case_id) REFERENCES tax_case (case_id),
    CONSTRAINT callback_is_by_a_worker FOREIGN KEY (worker_no) REFERENCES case_worker (worker_no)
);

INSERT INTO callback (case_id, worker_no, call_on, note) VALUES
    (1042, 'W07', '2027-02-16', 'Ask for the second pay slip.');
