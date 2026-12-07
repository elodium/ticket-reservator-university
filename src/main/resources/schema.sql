CREATE TABLE IF NOT EXISTS seats (
    id INTEGER PRIMARY KEY,
    hall_id INTEGER NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    row_number INTEGER NOT NULL CHECK (row_number > 0),
    seat_number INTEGER NOT NULL CHECK (seat_number > 0),
    type VARCHAR(16) NOT NULL,
    UNIQUE (hall_id, row_number, seat_number)
);
