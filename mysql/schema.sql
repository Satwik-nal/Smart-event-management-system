-- ============================================================================
-- Smart Event Management System (SEMS) - MySQL 8+ Relational Schema
-- Engine: InnoDB (ACID Transactions, Row-Level Locking, Foreign Keys)
-- ============================================================================

DROP DATABASE IF EXISTS sems_db;
CREATE DATABASE sems_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE sems_db;

-- ----------------------------------------------------------------------------
-- 1. USERS (JPA SINGLE_TABLE Inheritance: Attendee, Organizer, Admin)
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_type         VARCHAR(30)  NOT NULL,          -- ATTENDEE, ORGANIZER, ADMIN
    full_name         VARCHAR(120) NOT NULL,
    email             VARCHAR(180) NOT NULL UNIQUE,
    password_hash     VARCHAR(255) NOT NULL,
    phone             VARCHAR(30),
    role              VARCHAR(30)  NOT NULL,
    interests_json    JSON,                           -- Attendee preference tags
    organization_name VARCHAR(150),                   -- Organizer-specific attribute
    created_at        DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at        DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. VENUES (Hall-level scheduling for Venue Clash Detection)
-- ----------------------------------------------------------------------------
CREATE TABLE venues (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(150) NOT NULL,
    address      VARCHAR(255) NOT NULL,
    city         VARCHAR(100) NOT NULL,
    max_capacity INT          NOT NULL CHECK (max_capacity > 0),
    created_at   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    INDEX idx_venues_city (city)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. EVENTS (JPA JOINED Inheritance: Event -> Workshop, Hackathon, CulturalEvent)
-- ----------------------------------------------------------------------------
CREATE TABLE events (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_kind    VARCHAR(30)  NOT NULL,              -- WORKSHOP, HACKATHON, CULTURAL
    delivery_mode VARCHAR(20)  NOT NULL DEFAULT 'IN_PERSON', -- IN_PERSON, VIRTUAL
    title         VARCHAR(200) NOT NULL,
    description   TEXT         NOT NULL,
    category      VARCHAR(80)  NOT NULL,
    tags          VARCHAR(255),
    start_time    DATETIME(6)  NOT NULL,
    end_time      DATETIME(6)  NOT NULL,
    status        VARCHAR(30)  NOT NULL DEFAULT 'PUBLISHED',
    pricing_mode  VARCHAR(30)  NOT NULL DEFAULT 'DYNAMIC',
    venue_id      BIGINT,
    hall_name     VARCHAR(120),
    platform      VARCHAR(80),
    stream_url    VARCHAR(500),
    reminder_sent BOOLEAN      NOT NULL DEFAULT FALSE,
    organizer_id  BIGINT       NOT NULL,
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_events_organizer FOREIGN KEY (organizer_id) REFERENCES users (id),
    CONSTRAINT fk_events_venue     FOREIGN KEY (venue_id)     REFERENCES venues (id),
    CONSTRAINT chk_event_dates CHECK (end_time > start_time),
    INDEX idx_events_status_start (status, start_time),
    INDEX idx_events_category (category),
    INDEX idx_events_venue_time (venue_id, hall_name, start_time, end_time)
) ENGINE=InnoDB;

CREATE TABLE workshop_events (
    id               BIGINT PRIMARY KEY,
    instructor_name  VARCHAR(120)   NOT NULL,
    material_fee     DECIMAL(10, 2) NOT NULL DEFAULT 50.00,
    max_seats_per_tx INT            NOT NULL DEFAULT 5,
    CONSTRAINT fk_workshop_event FOREIGN KEY (id) REFERENCES events (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE hackathon_events (
    id               BIGINT PRIMARY KEY,
    theme            VARCHAR(150) NOT NULL,
    min_team_size    INT          NOT NULL DEFAULT 2,
    max_team_size    INT          NOT NULL DEFAULT 4,
    prize_pool       DECIMAL(12, 2) NOT NULL DEFAULT 50000.00,
    CONSTRAINT fk_hackathon_event FOREIGN KEY (id) REFERENCES events (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE cultural_events (
    id               BIGINT PRIMARY KEY,
    headliner        VARCHAR(150) NOT NULL,
    age_restriction  VARCHAR(40)  NOT NULL DEFAULT 'All Ages',
    dress_code       VARCHAR(80)  DEFAULT 'Smart Casual',
    CONSTRAINT fk_cultural_event FOREIGN KEY (id) REFERENCES events (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. TICKET TIERS (Encapsulated seat count changed only via register() / cancel())
-- ----------------------------------------------------------------------------
CREATE TABLE ticket_tiers (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id        BIGINT         NOT NULL,
    tier_name       VARCHAR(80)    NOT NULL,
    base_price      DECIMAL(10, 2) NOT NULL CHECK (base_price >= 0),
    total_seats     INT            NOT NULL CHECK (total_seats > 0),
    available_seats INT            NOT NULL CHECK (available_seats >= 0),
    version         BIGINT         NOT NULL DEFAULT 0,
    created_at      DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_tiers_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT chk_tier_capacity CHECK (available_seats <= total_seats),
    INDEX idx_tiers_event (event_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. BOOKINGS & PAYMENTS
-- ----------------------------------------------------------------------------
CREATE TABLE bookings (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_reference VARCHAR(40)    NOT NULL UNIQUE,
    attendee_id       BIGINT         NOT NULL,
    event_id          BIGINT         NOT NULL,
    ticket_tier_id    BIGINT         NOT NULL,
    quantity          INT            NOT NULL CHECK (quantity > 0),
    total_amount      DECIMAL(10, 2) NOT NULL CHECK (total_amount >= 0),
    status            VARCHAR(30)    NOT NULL DEFAULT 'CONFIRMED', -- CONFIRMED, CANCELLED
    created_at        DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at        DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_bookings_attendee FOREIGN KEY (attendee_id) REFERENCES users (id),
    CONSTRAINT fk_bookings_event    FOREIGN KEY (event_id) REFERENCES events (id),
    CONSTRAINT fk_bookings_tier     FOREIGN KEY (ticket_tier_id) REFERENCES ticket_tiers (id),
    INDEX idx_bookings_attendee (attendee_id),
    INDEX idx_bookings_event (event_id)
) ENGINE=InnoDB;

CREATE TABLE payments (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id            BIGINT         NOT NULL UNIQUE,
    amount                DECIMAL(10, 2) NOT NULL,
    payment_method        VARCHAR(30)    NOT NULL,    -- CARD, UPI
    transaction_reference VARCHAR(80)    NOT NULL UNIQUE,
    status                VARCHAR(30)    NOT NULL,    -- SUCCESS, REFUNDED, FAILED
    paid_at               DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    created_at            DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at            DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. TICKETS (QR Code Pass & Entry Attendance)
-- ----------------------------------------------------------------------------
CREATE TABLE tickets (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id    BIGINT       NOT NULL,
    qr_token      VARCHAR(100) NOT NULL UNIQUE,
    status        VARCHAR(30)  NOT NULL DEFAULT 'VALID', -- VALID, CHECKED_IN, CANCELLED
    checked_in_at DATETIME(6),
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_tickets_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    INDEX idx_tickets_qr (qr_token)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. SMART WAITLIST (Auto-promoted FIFO on cancellation)
-- ----------------------------------------------------------------------------
CREATE TABLE waitlist_entries (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id           BIGINT      NOT NULL,
    ticket_tier_id     BIGINT      NOT NULL,
    attendee_id        BIGINT      NOT NULL,
    requested_quantity INT         NOT NULL CHECK (requested_quantity > 0),
    status             VARCHAR(30) NOT NULL DEFAULT 'WAITING', -- WAITING, PROMOTED, EXPIRED
    created_at         DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at         DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_waitlist_event    FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_waitlist_tier     FOREIGN KEY (ticket_tier_id) REFERENCES ticket_tiers (id) ON DELETE CASCADE,
    CONSTRAINT fk_waitlist_attendee FOREIGN KEY (attendee_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_waitlist_fifo (ticket_tier_id, status, created_at)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 8. EVENT FEEDBACK & RATINGS
-- ----------------------------------------------------------------------------
CREATE TABLE feedbacks (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id    BIGINT      NOT NULL,
    attendee_id BIGINT      NOT NULL,
    rating      INT         NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment     TEXT,
    created_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_feedback_event    FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_feedback_attendee FOREIGN KEY (attendee_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_feedback_user_event UNIQUE (event_id, attendee_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 9. NOTIFICATION LOGS (Email & SMS confirmations + Event Reminders)
-- ----------------------------------------------------------------------------
CREATE TABLE notification_logs (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    channel   VARCHAR(20)  NOT NULL,                 -- EMAIL, SMS
    recipient VARCHAR(180) NOT NULL,
    subject   VARCHAR(200) NOT NULL,
    message   TEXT         NOT NULL,
    sent_at   DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB;
