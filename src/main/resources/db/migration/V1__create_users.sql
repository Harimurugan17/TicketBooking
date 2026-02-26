CREATE TABLE users (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    email          VARCHAR(255) NOT NULL UNIQUE,
    password       VARCHAR(255) NOT NULL,
    full_name      VARCHAR(255) NOT NULL,
    phone          VARCHAR(20),
    role           ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at     DATETIME(6),
    updated_at     DATETIME(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Default admin account (password: admin123 — BCrypt encoded)
INSERT INTO users (email, password, full_name, role, email_verified, created_at, updated_at)
VALUES (
    'admin@ticketbooking.com',
    '$2a$12$qMoVMCb/PKaFIqmY7Jw3.O3bGpAW6bJSP3VGFwJ9XfxX.dIWLguUi',
    'System Admin',
    'ADMIN',
    TRUE,
    NOW(),
    NOW()
);
