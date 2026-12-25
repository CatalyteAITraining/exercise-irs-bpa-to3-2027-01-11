-- The tools that the shed owns, and each time that one of them was lent.
CREATE TABLE tool (
    code TEXT PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE loan (
    loan_id     INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tool_code   TEXT NOT NULL REFERENCES tool (code),
    member      TEXT NOT NULL,
    lent_on     DATE NOT NULL,
    returned_on DATE,
    CHECK (returned_on >= lent_on)
);

INSERT INTO tool (code, name) VALUES
    ('DRILL-1', 'Electric drill'),
    ('LADDER-1', 'Ladder, 3 meters'),
    ('LADDER-2', 'Ladder, 5 meters'),
    ('SAW-1', 'Hand saw'),
    ('SPADE-1', 'Garden spade');
