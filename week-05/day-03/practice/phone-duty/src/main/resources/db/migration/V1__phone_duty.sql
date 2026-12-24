-- Who answers the desk's phone on a day, and at which extension. A day has one duty at most.
CREATE TABLE phone_duty (
    duty_day   date PRIMARY KEY,
    worker_no  text NOT NULL,
    extension  text NOT NULL
);

INSERT INTO phone_duty (duty_day, worker_no, extension) VALUES
    ('2027-02-11', 'W07', '4107'),
    ('2027-02-12', 'W07', '4107');
