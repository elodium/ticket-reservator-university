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

CREATE TABLE IF NOT EXISTS reservations (
    id INTEGER PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id),
    screening_id INTEGER NOT NULL REFERENCES screenings(id),
    status VARCHAR(16) NOT NULL,
    total_price NUMERIC NOT NULL CHECK (total_price >= 0),
    created_at TEXT NOT NULL,
    payment_deadline TEXT NOT NULL,
    confirmed_at TEXT
);

CREATE TABLE IF NOT EXISTS reservation_seats (
    id INTEGER PRIMARY KEY,
    reservation_id INTEGER NOT NULL REFERENCES reservations(id),
    seat_id INTEGER NOT NULL REFERENCES seats(id),
    screening_id INTEGER NOT NULL REFERENCES screenings(id),
    price NUMERIC NOT NULL CHECK (price >= 0),
    active BOOLEAN NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_reservation_seats_active_seat
    ON reservation_seats(screening_id, seat_id) WHERE active = 1;

CREATE INDEX IF NOT EXISTS idx_reservations_status_deadline ON reservations(status, payment_deadline);
