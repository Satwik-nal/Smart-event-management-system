-- ============================================================================
-- Smart Event Management System (SEMS) - Operations & Analytics SQL Queries
-- ============================================================================

USE sems_db;

-- 1. Venue Clash Check (Find overlapping bookings in same venue + hall)
SELECT e.id, e.title, e.hall_name, e.start_time, e.end_time
FROM events e
WHERE e.venue_id = 1
  AND e.hall_name = 'Lab Hall A'
  AND e.status <> 'CANCELLED'
  AND e.start_time < '2027-05-10 18:00:00'
  AND e.end_time   > '2027-05-10 10:00:00';

-- 2. Event Registrations, Attendance & Average Rating Analytics
SELECT
    e.id AS event_id,
    e.event_kind,
    e.title,
    SUM(tt.total_seats) AS total_capacity,
    SUM(tt.total_seats - tt.available_seats) AS registered_seats,
    COALESCE(SUM(CASE WHEN t.status = 'CHECKED_IN' THEN 1 ELSE 0 END), 0) AS attended_count,
    ROUND(COALESCE(AVG(f.rating), 0), 2) AS avg_rating,
    COALESCE(SUM(CASE WHEN b.status = 'CONFIRMED' THEN b.total_amount ELSE 0 END), 0) AS total_revenue
FROM events e
JOIN ticket_tiers tt ON tt.event_id = e.id
LEFT JOIN bookings b ON b.ticket_tier_id = tt.id
LEFT JOIN tickets t ON t.booking_id = b.id
LEFT JOIN feedbacks f ON f.event_id = e.id
GROUP BY e.id, e.event_kind, e.title;
