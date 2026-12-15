CREATE TABLE IF NOT EXISTS cinema.staff_center_assignments (
    user_id   UUID NOT NULL,
    center_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, center_id),

    CONSTRAINT fk_staff_center
        FOREIGN KEY (center_id)
        REFERENCES cinema.cinema_center (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_staff_user
        FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE CASCADE
);