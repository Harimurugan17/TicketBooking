CREATE TABLE seats (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id    BIGINT NOT NULL,
    seat_number VARCHAR(20) NOT NULL,
    section     VARCHAR(50) NOT NULL,
    price       DECIMAL(10, 2) NOT NULL,
    status      ENUM('AVAILABLE', 'RESERVED', 'BOOKED', 'BLOCKED') NOT NULL DEFAULT 'AVAILABLE',
    version     BIGINT NOT NULL DEFAULT 0,  -- optimistic locking
    CONSTRAINT fk_seat_event FOREIGN KEY (event_id) REFERENCES events(id),
    UNIQUE KEY ux_seat_event (event_id, seat_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
