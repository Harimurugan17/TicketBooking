-- V6: Seed events for all cities (venues 1-5 already created in V2)
INSERT INTO events (venue_id, title, description, event_date, base_price, status, created_at, updated_at) VALUES

-- Chennai (venue_id = 1)
(1, 'AR Rahman Live in Concert',
 'An unforgettable evening with the Mozart of Madras. Featuring 30+ hit songs spanning three decades.',
 DATE_ADD(NOW(), INTERVAL 15 DAY), 1500.00, 'UPCOMING', NOW(), NOW()),

(1, 'Chennai Super Kings Fan Fest 2026',
 'Pre-season fan bonanza with live performances, meet and greet with CSK players, and exclusive merchandise.',
 DATE_ADD(NOW(), INTERVAL 22 DAY), 800.00, 'UPCOMING', NOW(), NOW()),

-- Mumbai (venue_id = 2)
(2, 'Coldplay India Tour - Mumbai Night 1',
 'Experience Music of the Spheres live at NSCI Dome. Spectacular light show, confetti cannons, and 3 hours of pure magic.',
 DATE_ADD(NOW(), INTERVAL 30 DAY), 5000.00, 'UPCOMING', NOW(), NOW()),

(2, 'Sunburn Mumbai 2026',
 'Asia biggest electronic music festival. Headlined by Martin Garrix, Tiesto, and Alesso.',
 DATE_ADD(NOW(), INTERVAL 45 DAY), 2500.00, 'UPCOMING', NOW(), NOW()),

-- Bengaluru (venue_id = 3)
(3, 'Arijit Singh Acoustic Live',
 'Intimate acoustic concert by Bollywood most beloved voice. Stripped-down versions of all your favourite songs.',
 DATE_ADD(NOW(), INTERVAL 20 DAY), 2000.00, 'UPCOMING', NOW(), NOW()),

(3, 'NH7 Weekender Bengaluru',
 'India happiest music festival. 3 stages, 40+ artists, food courts, and a whole weekend of indie bliss.',
 DATE_ADD(NOW(), INTERVAL 60 DAY), 1800.00, 'UPCOMING', NOW(), NOW()),

-- Hyderabad (venue_id = 4)
(4, 'Diljit Dosanjh - Dil-Luminati Tour',
 'The global Punjabi sensation brings his record-breaking tour to Hyderabad. Bhangra, EDM, and pure energy.',
 DATE_ADD(NOW(), INTERVAL 35 DAY), 3000.00, 'UPCOMING', NOW(), NOW()),

-- Delhi (venue_id = 5)
(5, 'IPL 2026 Final',
 'The grand finale of IPL 2026. Witness cricket history at the iconic Jawaharlal Nehru Stadium.',
 DATE_ADD(NOW(), INTERVAL 50 DAY), 4000.00, 'UPCOMING', NOW(), NOW()),

(5, 'Imagine Dragons India Tour',
 'Thunder, Demons, Believer - hear them all live as Imagine Dragons rocks Delhi for the first time.',
 DATE_ADD(NOW(), INTERVAL 40 DAY), 3500.00, 'UPCOMING', NOW(), NOW());
