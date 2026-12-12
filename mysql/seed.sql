-- ============================================================================
-- Smart Event Management System (SEMS) - Sample Seed Data
-- Demo Password for all users: Password@123
-- ============================================================================

USE sems_db;

INSERT INTO venues (id, name, address, city, max_capacity) VALUES
(1, 'Grand Tech Convention Center', '100 Innovation Blvd', 'Bengaluru', 1500),
(2, 'Skyline Auditorium', '42 Harbor Drive', 'Mumbai', 800),
(3, 'Campus Innovation Hub', '12 University Rd', 'Hyderabad', 400);

INSERT INTO users (id, user_type, full_name, email, password_hash, phone, role, interests_json, organization_name) VALUES
(1, 'ADMIN',     'Platform Admin',  'admin@sems.io',     '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E0X7rB5lQ8rV1jS6dI8sT0sR2l6a', '+91-9000000001', 'ADMIN',     NULL, NULL),
(2, 'ORGANIZER', 'Nova Events Hub', 'organizer@sems.io', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E0X7rB5lQ8rV1jS6dI8sT0sR2l6a', '+91-9000000002', 'ORGANIZER', NULL, 'Nova Events Pvt Ltd'),
(3, 'ATTENDEE',  'Alice Sharma',    'alice@sems.io',     '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E0X7rB5lQ8rV1jS6dI8sT0sR2l6a', '+91-9000000003', 'ATTENDEE',  '["AI","Java","Architecture","Workshop"]', NULL),
(4, 'ATTENDEE',  'Bob Verma',       'bob@sems.io',       '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E0X7rB5lQ8rV1jS6dI8sT0sR2l6a', '+91-9000000004', 'ATTENDEE',  '["Music","Cultural","Hackathon"]', NULL);

INSERT INTO events (id, event_kind, delivery_mode, title, description, category, tags, start_time, end_time, status, pricing_mode, venue_id, hall_name, platform, stream_url, reminder_sent, organizer_id) VALUES
(1, 'WORKSHOP', 'IN_PERSON', 'Java 21 & Spring Boot OOP Masterclass',
 'Hands-on coding workshop covering OOP design patterns, REST APIs, and MySQL transactions.',
 'Technology', 'Java,Spring,OOP,Workshop',
 DATE_ADD(NOW(), INTERVAL 18 HOUR), DATE_ADD(NOW(), INTERVAL 24 HOUR),
 'PUBLISHED', 'DYNAMIC', 1, 'Lab Hall A', NULL, NULL, FALSE, 2),
(2, 'HACKATHON', 'IN_PERSON', 'Smart Campus AI Hackathon 2027',
 '24-hour team hackathon building intelligent campus sustainability and event tools.',
 'Innovation', 'AI,Hackathon,Cloud,Java',
 DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 11 DAY),
 'PUBLISHED', 'DYNAMIC', 3, 'Main Arena', NULL, NULL, FALSE, 2),
(3, 'CULTURAL', 'IN_PERSON', 'Indie Soundwave & Cultural Night',
 'Live indie bands, digital art showcases, and food stalls under the open sky.',
 'Cultural', 'Music,Cultural,Art,Fest',
 DATE_ADD(NOW(), INTERVAL 16 DAY), DATE_ADD(NOW(), INTERVAL 16 DAY) + INTERVAL 5 HOUR,
 'PUBLISHED', 'EARLY_BIRD', 2, 'Rooftop Amphitheater', NULL, NULL, FALSE, 2),
(4, 'WORKSHOP', 'VIRTUAL', 'Distributed Systems & Docker Live Lab',
 'Live online engineering workshop with real-time architecture walkthroughs.',
 'Technology', 'Cloud,Docker,Architecture',
 DATE_ADD(NOW(), INTERVAL 22 DAY), DATE_ADD(NOW(), INTERVAL 22 DAY) + INTERVAL 4 HOUR,
 'PUBLISHED', 'STANDARD', NULL, NULL, 'Zoom Enterprise', 'https://stream.sems.io/docker-lab', FALSE, 2);

INSERT INTO workshop_events (id, instructor_name, material_fee, max_seats_per_tx) VALUES
(1, 'Dr. Vikram Mehta', 75.00, 5),
(4, 'Priya Nair',       25.00, 5);

INSERT INTO hackathon_events (id, theme, min_team_size, max_team_size, prize_pool) VALUES
(2, 'AI for Sustainable Cities', 2, 4, 100000.00);

INSERT INTO cultural_events (id, headliner, age_restriction, dress_code) VALUES
(3, 'The Midnight Echoes', 'All Ages', 'Festive Casual');

INSERT INTO ticket_tiers (id, event_id, tier_name, base_price, total_seats, available_seats, version) VALUES
(1, 1, 'Hands-On Seat',   799.00, 50,  10, 0),
(2, 1, 'Audit Only',      399.00, 100, 65, 0),
(3, 2, 'Hacker Pass',     499.00, 120, 0,  0),  -- Sold out to demo Smart Waitlist!
(4, 3, 'VIP Lounge',     1499.00, 80,  15, 0),
(5, 3, 'General Entry',   599.00, 300, 220, 0),
(6, 4, 'Live Stream Pro', 349.00, 500, 410, 0);
