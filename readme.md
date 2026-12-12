# Smart Event Management System (SEMS)

A full-stack **Smart Event Management System** built using **Java Object-Oriented Programming (OOP)** principles, **Spring Boot 3**, **MySQL 8+**, and **React + TypeScript**.

---

## Core OOP Concepts Demonstrated

1. **Inheritance**: `Admin`, `Organizer`, and `Attendee` extend the abstract `User` entity (`SINGLE_TABLE` inheritance). `Workshop`, `Hackathon`, and `CulturalEvent` extend the abstract `Event` entity (`JOINED` inheritance), and all entities inherit audit fields from `BaseEntity`.
2. **Polymorphism**: `Workshop`, `Hackathon`, and `CulturalEvent` each override `calculateFee(...)` and `getEventRules()` to compute fees and rules their own way (lab material fees + group discounts, team discounts, festive squad passes).
3. **Encapsulation**: `TicketTier` keeps `totalSeats` and `availableSeats` strictly `private` with no public setters—seat count can only be changed through `register(int)` and `cancel(int)` guarded by `@Version` optimistic locking.
4. **Abstraction**: `NotificationService` interface with `EmailNotificationService` and `SmsNotificationService` implementations, plus `PricingStrategy` and `AbstractPaymentProcessor`.

---

## Implemented Features

### Core Demo Features
- **QR Code Tickets**: Every registration generates unique QR tokens + Base64 QR codes (ZXing) scanned at entry (`/api/checkin/verify`) to mark attendance (`CHECKED_IN`).
- **Seat Limits & Auto-Waitlist**: When an attendee cancels (`POST /api/bookings/{id}/cancel`), `TicketTier.cancel()` restores seats and automatically promotes + registers the next waiting attendee in FIFO order.
- **Role-Based Dashboards**: Separate views for **Admin** (`/admin`), **Organizer** (`/organizer`), and **Attendee** (`/bookings`).
- **Email & SMS Confirmations + Event Reminders**: Sent on registration, waitlist promotion, and via `@Scheduled` 24-hour pre-event reminders (plus manual trigger `POST /api/events/{id}/reminders`).
- **Search & Filters**: Filter published events by **date**, **category**, **venue**, and **keyword**.

### Smart Add-On Features
- **Venue Clash Detection**: Blocks creating two overlapping in-person events in the same venue hall (`409 Conflict`).
- **Recommendations**: Personalized event scoring based on user interests and past registrations.
- **PDF Attendance Certificates**: Generates downloadable PDF certificates via OpenPDF (`GET /api/certificates/booking/{bookingId}`) for checked-in attendees.
- **Feedback & Analytics Charts**: 1–5 star ratings, written reviews, and visual Registrations vs Attendance charts.

---

## Frontend Color Palette
- **Primary (Navbar, Buttons):** Indigo `#4F46E5`
- **Accent ("Register" CTA, Highlights with dark text):** Amber `#F59E0B` (`#111827` text)
- **Background:** Off-white `#F9FAFB`
- **Text:** Dark slate `#111827`
- **Success:** Green `#16A34A`
- **Error / Sold out:** Red `#DC2626`

---

## Quick Start

1. **MySQL 8+**:
   ```bash
   /usr/local/mysql/bin/mysql -u root -p < mysql/schema.sql
   /usr/local/mysql/bin/mysql -u root -p sems_db < mysql/seed.sql
   ```
2. **Backend**:
   ```bash
   cd backend
   DB_USERNAME=root DB_PASSWORD="your_mysql_password" mvn spring-boot:run
   ```
3. **Frontend**:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Demo login password for `admin@sems.io`, `organizer@sems.io`, `alice@sems.io`: `Password@123`.
