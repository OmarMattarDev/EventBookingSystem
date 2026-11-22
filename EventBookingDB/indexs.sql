
-- =====================================
-- INDEXES
-- =====================================

CREATE INDEX idx_events_venue
ON events(venue_id);

CREATE INDEX idx_events_status_date
ON events(event_status, start_date);

CREATE INDEX idx_tickets_event
ON ticket_types(event_id);

CREATE INDEX idx_bookings_customer
ON bookings(customer_id);

CREATE INDEX idx_bookings_event
ON bookings(event_id);

CREATE INDEX idx_booking_items_ticket
ON booking_items(ticket_type_id);

CREATE INDEX idx_payments_status
ON payments(payment_status);
