# Event & Ticket Booking Management System

A Java-based Event & Ticket Booking Management System built using **JDBC** and **MySQL**. The application manages customers, venues, events, ticket types, bookings, payments, cancellations, and system reports.

## Overview

This project demonstrates how to build a structured Java database application using JDBC, layered architecture, and transaction management.

It separates database operations, business logic, and application workflows into dedicated packages to improve code organization, maintainability, and reusability.

## Features

### Customer Management
- Add and retrieve customers.
- Search for customers.
- Manage customer information and status.

### Venue Management
- Add and retrieve venues.
- Search venues by city.
- Check venue capacity.
- Manage venue information and status.

### Event Management
- Create and retrieve events.
- Organize events by type.
- Manage event dates and status.
- Retrieve upcoming events.

### Ticket Management
- Create ticket types for events.
- Define ticket prices and quantities.
- Track sold and available tickets.
- Prevent bookings from exceeding available inventory.

### Booking Management
- Create bookings for customers and events.
- Support multiple ticket types in one booking.
- Calculate booking totals.
- Manage booking statuses.

### Payment Management
- Record successful payments.
- Record failed payments.
- Support different payment methods.
- Track payment statuses.

### Cancellation Management
- Cancel existing bookings.
- Restore ticket inventory.
- Handle payment status changes.
- Process refunds for previously paid bookings.

### Reporting
The system provides reports for:
- Bookings and revenue.
- Events and ticket availability.
- Customers and booking statistics.
- Venues and capacity.
- Payments, paid amounts, and refunded amounts.

## Technologies Used

- Java
- JDBC (Java Database Connectivity)
- MySQL
- MySQL Connector/J
- SQL
- IntelliJ IDEA

## Architecture

The project follows a layered structure:

| Layer | Responsibility |
|---|---|
| Model | Represents application entities and data. |
| DAO | Handles database access and SQL operations. |
| Service | Contains business logic and coordinates DAO operations. |
| Workflow | Coordinates multiple services to execute complete business processes. |
| Report | Generates system reports and statistics. |
| Config | Manages database connectivity. |
| Application | Contains the application entry point. |

## Project Structure

```text
EventBookingSystem/
│
├── EventBookingDB/
│   ├── database_setup.sql
│   ├── tables.sql
│   ├── indexs.sql
│   └── basic_queries.sql
│
├── src/
│   ├── com/
│   │   └── eventbooking/
│   │       ├── application/
│   │       │   └── Main.java
│   │       │
│   │       ├── config/
│   │       │   └── DatabaseConnection.java
│   │       │
│   │       ├── dao/
│   │       │   ├── BookingDAO.java
│   │       │   ├── BookingItemDAO.java
│   │       │   ├── CustomerDAO.java
│   │       │   ├── EventDAO.java
│   │       │   ├── PaymentDAO.java
│   │       │   ├── TicketTypeDAO.java
│   │       │   └── VenueDAO.java
│   │       │
│   │       ├── model/
│   │       │   ├── enums/
│   │       │   ├── Booking.java
│   │       │   ├── BookingItem.java
│   │       │   ├── Customer.java
│   │       │   ├── Event.java
│   │       │   ├── Payment.java
│   │       │   ├── TicketType.java
│   │       │   └── Venue.java
│   │       │
│   │       ├── report/
│   │       ├── service/
│   │       └── workflow/
│   │
│   └── config/
│       └── database.properties.example
│
├── .gitignore
└── README.md
```

## Database Design

The project uses a MySQL database named `EventBookingDB`.

It contains seven main tables:

| Table | Description |
|---|---|
| customers | Stores customer information. |
| venues | Stores venue details and capacity. |
| events | Stores event information and venue relationships. |
| ticket_types | Stores ticket categories, prices, and quantities. |
| bookings | Stores customer bookings and their statuses. |
| booking_items | Stores the ticket items associated with each booking. |
| payments | Stores payment details and statuses. |

The database uses primary keys, foreign keys, unique constraints, and indexes to maintain data integrity and improve query performance.

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/EventBookingSystem.git
```

Open the project in IntelliJ IDEA.

### 2. Create the Database

Open the SQL files inside the `EventBookingDB` folder and execute them in this order:

1. `database_setup.sql`
2. `tables.sql`
3. `indexs.sql`

The `basic_queries.sql` file contains additional SQL queries for exploring and testing the database.

### 3. Configure Database Connection

Navigate to:

```text
src/config/
```

Create a copy of:

```text
database.properties.example
```

Rename the copy to:

```text
database.properties
```

Configure your local MySQL credentials:

```properties
db.url=jdbc:mysql://localhost:3306/EventBookingDB
db.username=root
db.password=your_password
```

Update the values according to your local MySQL configuration.

**Important:** The actual `database.properties` file contains local credentials and should not be committed to GitHub.

### 4. Add MySQL Connector/J

Make sure MySQL Connector/J is available in the project's classpath so that JDBC can connect to MySQL.

### 5. Run the Application

Run the following class:

```text
com.eventbooking.application.Main
```

The application runs its demonstration scenarios and uses the configured MySQL database.

The demo data initialization is designed for an empty database. Use a clean database before running the initial demonstration.

## Key Concepts Demonstrated

- JDBC and database connectivity.
- PreparedStatement and ResultSet.
- CRUD operations.
- DAO Pattern.
- Service Layer Architecture.
- Separation of Concerns.
- Object-Oriented Programming.
- Java Enums.
- SQL Constraints and Relationships.
- Transaction Management.
- Exception Handling.
- Try-with-resources.
- Business Workflow Coordination.
- Database Reporting and Aggregation.

## Future Improvements

- Add a graphical user interface or REST API.
- Introduce automated unit and integration tests.
- Improve concurrent ticket inventory handling.
- Add Maven for dependency management.
- Introduce Spring Boot for a web-based version.

## Author

**Omar Mattar**

Java Backend Development

GitHub: https://github.com/OmarMattarDev