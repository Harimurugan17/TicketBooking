CREATE TABLE venues (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(255) NOT NULL,
    city           VARCHAR(100) NOT NULL,
    address        VARCHAR(500) NOT NULL,
    total_capacity INT NOT NULL DEFAULT 0,
    created_at     DATETIME(6),
    updated_at     DATETIME(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE events (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    venue_id    BIGINT NOT NULL,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    event_date  DATETIME(6) NOT NULL,
    base_price  DECIMAL(10, 2) NOT NULL,
    status      ENUM('UPCOMING', 'ONGOING', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'UPCOMING',
    created_at  DATETIME(6),
    updated_at  DATETIME(6),
    CONSTRAINT fk_event_venue FOREIGN KEY (venue_id) REFERENCES venues(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- All 5 venues seeded here so V6 events can reference ids 1-5
INSERT INTO venues (name, city, address, total_capacity, created_at, updated_at) VALUES
('Chennai Trade Centre',       'Chennai',   'Nandambakkam, Chennai 600089',          5000, NOW(), NOW()),
('NSCI Dome',                  'Mumbai',    'Worli, Mumbai 400018',                 12000, NOW(), NOW()),
('Palace Grounds',             'Bengaluru', 'Mekhri Circle, Bengaluru 560080',      20000, NOW(), NOW()),
('Gachibowli Indoor Stadium',  'Hyderabad', 'Gachibowli, Hyderabad 500032',          5000, NOW(), NOW()),
('Jawaharlal Nehru Stadium',   'Delhi',     'Lodhi Road, New Delhi 110003',         75000, NOW(), NOW());
