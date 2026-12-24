-- The rooms of a made-up office, with last month's bookings.
CREATE TABLE room (
    room_id   integer PRIMARY KEY,
    name      text NOT NULL,
    seats     integer NOT NULL,
    bookings  integer NOT NULL,
    hours     numeric(6,2) NOT NULL
);

INSERT INTO room (room_id, name, seats, bookings, hours) VALUES
    (1, 'Maple',  8, 12, 18.00),
    (2, 'Cedar',  4,  5, 10.00),
    (3, 'Birch', 20,  0,  0.00),
    (4, 'Aspen',  6,  8, 10.00);
