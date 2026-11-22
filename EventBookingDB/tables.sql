
-- =====================================
-- 1. CUSTOMERS
-- =====================================

CREATE TABLE customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20) UNIQUE,
    customer_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CHECK (customer_status IN ('ACTIVE', 'INACTIVE'))
);


-- =====================================
-- 2. VENUES
-- =====================================

CREATE TABLE venues (
    venue_id INT PRIMARY KEY AUTO_INCREMENT,
    venue_name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    capacity INT NOT NULL,
    venue_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    CHECK (capacity > 0),
    CHECK (venue_status IN ('ACTIVE', 'INACTIVE'))
);


-- =====================================
-- 3. EVENTS
-- =====================================

CREATE TABLE events (
    event_id INT PRIMARY KEY AUTO_INCREMENT,
    venue_id INT NOT NULL,
    event_name VARCHAR(150) NOT NULL,
    description TEXT,
    event_type VARCHAR(50) NOT NULL,
    start_date DATETIME NOT NULL,
    end_date DATETIME NOT NULL,
    event_status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_events_venues
        FOREIGN KEY (venue_id)
        REFERENCES venues(venue_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CHECK (end_date > start_date),
    CHECK (event_status IN ('SCHEDULED', 'CANCELLED', 'COMPLETED'))
);


-- =====================================
-- 4. TICKET TYPES
-- =====================================

CREATE TABLE ticket_types (
    ticket_type_id INT PRIMARY KEY AUTO_INCREMENT,
    event_id INT NOT NULL,
    ticket_name VARCHAR(50) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    total_quantity INT NOT NULL,
    sold_quantity INT NOT NULL DEFAULT 0,

    CONSTRAINT fk_tickets_events
        FOREIGN KEY (event_id)
        REFERENCES events(event_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT uq_event_ticket_name
        UNIQUE (event_id, ticket_name),

    CHECK (price > 0),
    CHECK (total_quantity > 0),
    CHECK (sold_quantity >= 0),
    CHECK (sold_quantity <= total_quantity)
);


-- =====================================
-- 5. BOOKINGS
-- =====================================

CREATE TABLE bookings (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    event_id INT NOT NULL,
    booking_reference VARCHAR(30) NOT NULL UNIQUE,
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    booking_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    CONSTRAINT fk_bookings_customers
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_bookings_events
        FOREIGN KEY (event_id)
        REFERENCES events(event_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CHECK (total_amount >= 0),
    CHECK (booking_status IN ('PENDING', 'CONFIRMED', 'CANCELLED'))
);


-- =====================================
-- 6. BOOKING ITEMS
-- =====================================

CREATE TABLE booking_items (
    booking_item_id INT PRIMARY KEY AUTO_INCREMENT,
    booking_id INT NOT NULL,
    ticket_type_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,

    CONSTRAINT fk_booking_items_bookings
        FOREIGN KEY (booking_id)
        REFERENCES bookings(booking_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_booking_items_tickets
        FOREIGN KEY (ticket_type_id)
        REFERENCES ticket_types(ticket_type_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT uq_booking_ticket
        UNIQUE (booking_id, ticket_type_id),

    CHECK (quantity > 0),
    CHECK (unit_price > 0),
    CHECK (subtotal >= 0)
);


-- =====================================
-- 7. PAYMENTS
-- =====================================

CREATE TABLE payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    booking_id INT NOT NULL UNIQUE,
    payment_method VARCHAR(20) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    amount DECIMAL(10, 2) NOT NULL,
    payment_reference VARCHAR(100) UNIQUE,
    payment_date TIMESTAMP NULL,

    CONSTRAINT fk_payments_bookings
        FOREIGN KEY (booking_id)
        REFERENCES bookings(booking_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CHECK (payment_method IN ('CASH', 'CARD', 'WALLET')),
    CHECK (payment_status IN ('PENDING', 'PAID', 'FAILED', 'REFUNDED')),
    CHECK (amount > 0)
);
