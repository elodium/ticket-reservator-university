CREATE TABLE IF NOT EXISTS seats (
    id INTEGER PRIMARY KEY,
    hall_id INTEGER NOT NULL REFERENCES halls(id) ON DELETE CASCADE,
    row_number INTEGER NOT NULL CHECK (row_number > 0),
    seat_number INTEGER NOT NULL CHECK (seat_number > 0),
    type VARCHAR(16) NOT NULL,
    UNIQUE (hall_id, row_number, seat_number)
);

CREATE TABLE IF NOT EXISTS screenings (
    id INTEGER PRIMARY KEY,
    film_id INTEGER NOT NULL REFERENCES films(id),
    hall_id INTEGER NOT NULL REFERENCES halls(id),
    start_time TEXT NOT NULL,
    end_time TEXT NOT NULL CHECK (end_time > start_time),
    technology VARCHAR(16) NOT NULL,
    base_price NUMERIC NOT NULL CHECK (base_price >= 0)
);

CREATE INDEX IF NOT EXISTS idx_screenings_hall_start ON screenings(hall_id, start_time);
