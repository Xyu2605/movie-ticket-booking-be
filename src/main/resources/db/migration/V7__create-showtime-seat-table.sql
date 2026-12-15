
CREATE TABLE cinema.showtime_seat (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    showtime_id UUID NOT NULL,
    seat_id BIGINT NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    price NUMERIC(12, 2) NOT NULL,

    held_by_user_id UUID,
    hold_token VARCHAR(100),
    hold_expires_at TIMESTAMPTZ,

    version BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_showtime_seat
        UNIQUE (showtime_id, seat_id),

    CONSTRAINT fk_showtime_seat_showtime
        FOREIGN KEY (showtime_id)
        REFERENCES cinema.show_time(id),

    CONSTRAINT fk_showtime_seat_seat
        FOREIGN KEY (seat_id)
        REFERENCES cinema.seats(id)
);

-- Indexes for common queries
CREATE INDEX idx_showtime_seat_showtime_id
    ON cinema.showtime_seat(showtime_id);

CREATE INDEX idx_showtime_seat_seat_id
    ON cinema.showtime_seat(seat_id);

CREATE INDEX idx_showtime_seat_status
    ON cinema.showtime_seat(status);

CREATE INDEX idx_showtime_seat_hold_expires_at
    ON cinema.showtime_seat(hold_expires_at);
