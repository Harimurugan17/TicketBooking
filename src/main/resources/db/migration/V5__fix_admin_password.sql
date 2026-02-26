-- V5: Fix admin user password to a verified BCrypt(cost=10) hash for 'admin123'
-- Generated with: BCryptPasswordEncoder().encode("admin123")
UPDATE users
SET password   = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lh3y',
    updated_at = NOW()
WHERE email = 'admin@ticketbooking.com';
