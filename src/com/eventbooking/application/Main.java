
package com.eventbooking.application;

import com.eventbooking.config.DatabaseConnection;
import com.eventbooking.model.Customer;
import com.eventbooking.model.Event;
import com.eventbooking.model.TicketType;
import com.eventbooking.model.Venue;
import com.eventbooking.model.enums.*;
import com.eventbooking.report.*;
import com.eventbooking.service.*;
import com.eventbooking.workflow.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class Main {

    private final Connection connection;

    // Services
    private final CustomerService customerService;
    private final VenueService venueService;
    private final EventService eventService;
    private final TicketTypeService ticketTypeService;
    private final BookingService bookingService;
    private final BookingItemService bookingItemService;
    private final PaymentService paymentService;

    // Workflows
    private final BookingWorkflowService bookingWorkflowService;
    private final PaymentWorkflowService paymentWorkflowService;
    private final CancellationWorkflowService cancellationWorkflowService;

    // Reports
    private final BookingReportService bookingReportService;
    private final EventReportService eventReportService;
    private final CustomerReportService customerReportService;
    private final VenueReportService venueReportService;
    private final PaymentReportService paymentReportService;

    private Main(Connection connection) {
        this.connection = connection;

        customerService = new CustomerService(connection);
        venueService = new VenueService(connection);
        eventService = new EventService(connection);
        ticketTypeService = new TicketTypeService(connection);
        bookingService = new BookingService(connection);
        bookingItemService = new BookingItemService(connection);
        paymentService = new PaymentService(connection);

        bookingWorkflowService = new BookingWorkflowService(connection);
        paymentWorkflowService = new PaymentWorkflowService(connection);
        cancellationWorkflowService = new CancellationWorkflowService(connection);

        bookingReportService = new BookingReportService(connection);
        eventReportService = new EventReportService(connection);
        customerReportService = new CustomerReportService(connection);
        venueReportService = new VenueReportService(connection);
        paymentReportService = new PaymentReportService(connection);
    }

    public static void main(String[] args) {

        System.out.println("====================================================");
        System.out.println("       EVENT & TICKET BOOKING MANAGEMENT SYSTEM");
        System.out.println("                 AUTOMATED DEMO");
        System.out.println("====================================================");

        try (Connection connection = DatabaseConnection.getConnection()) {

            Main application = new Main(connection);
            application.runDemo();

            System.out.println("\nDemo completed successfully.");

        } catch (Exception exception) {

            System.err.println("\nThe application could not complete the demo.");
            System.err.println("Reason: " + exception.getMessage());

            exception.printStackTrace();
        }
    }

    private void runDemo() throws SQLException {

        ensureDatabaseIsEmpty();

        DemoData data = insertDemoData();

        displayInsertedData();

        testServices(data);

        runBookingScenarios(data);

        displayReports(data);
    }

    // ==================================================
    // 1. Insert Demo Data
    // ==================================================

    private void ensureDatabaseIsEmpty() throws SQLException {

        boolean hasExistingData =
                !customerService.getAllCustomers().isEmpty()
                        || !venueService.getAllVenues().isEmpty()
                        || !eventService.getAllEvents().isEmpty()
                        || !ticketTypeService.getAllTicketTypes().isEmpty()
                        || !bookingService.getAllBookings().isEmpty()
                        || !bookingItemService.getAllBookingItems().isEmpty()
                        || !paymentService.getAllPayments().isEmpty();

        if (hasExistingData) {

            throw new IllegalStateException(
                    "The database is not empty. This automated demo is designed "
                            + "for a clean EventBookingDB. Clear the demo tables or use "
                            + "a fresh database before running it again."
            );
        }
    }

    private DemoData insertDemoData() throws SQLException {

        printSection("1. INSERTING DEMO DATA");

        // Customers
        Customer customer1 = new Customer(
                "Omar",
                "Mattar",
                "omar.demo@example.com",
                "01000000001"
        );

        Customer customer2 = new Customer(
                "Ahmed",
                "Hassan",
                "ahmed.demo@example.com",
                "01000000002"
        );

        int customer1Id = customerService.addCustomer(customer1);
        int customer2Id = customerService.addCustomer(customer2);

        // Venues
        Venue venue1 = new Venue(
                "Cairo Technology Hall",
                "Nasr City, Conference District",
                "Cairo",
                1200
        );

        Venue venue2 = new Venue(
                "Alexandria Cultural Center",
                "El-Shatby, Alexandria",
                "Alexandria",
                800
        );

        int venue1Id = venueService.addVenue(venue1);
        int venue2Id = venueService.addVenue(venue2);

        // Events
        LocalDateTime firstEventStart =
                LocalDateTime.now().plusDays(30);

        LocalDateTime secondEventStart =
                LocalDateTime.now().plusDays(45);

        Event event1 = new Event(
                venue1Id,
                "Java Developers Conference",
                "A conference covering modern Java and backend development.",
                EventType.CONFERENCE,
                firstEventStart,
                firstEventStart.plusHours(8)
        );

        Event event2 = new Event(
                venue2Id,
                "Alexandria Music Festival",
                "A live music event featuring local performers.",
                EventType.FESTIVAL,
                secondEventStart,
                secondEventStart.plusHours(6)
        );

        int event1Id = eventService.addEvent(event1);
        int event2Id = eventService.addEvent(event2);

        // Ticket Types
        int standardTicketId = ticketTypeService.addTicketType(
                new TicketType(
                        event1Id,
                        "Standard",
                        new BigDecimal("250.00"),
                        300
                )
        );

        int vipTicketId = ticketTypeService.addTicketType(
                new TicketType(
                        event1Id,
                        "VIP",
                        new BigDecimal("500.00"),
                        100
                )
        );

        int festivalTicketId = ticketTypeService.addTicketType(
                new TicketType(
                        event2Id,
                        "General Admission",
                        new BigDecimal("350.00"),
                        400
                )
        );

        System.out.println("Customers inserted: "
                + customer1Id + ", " + customer2Id);

        System.out.println("Venues inserted: "
                + venue1Id + ", " + venue2Id);

        System.out.println("Events inserted: "
                + event1Id + ", " + event2Id);

        System.out.println("Ticket types inserted: "
                + standardTicketId + ", "
                + vipTicketId + ", "
                + festivalTicketId);

        return new DemoData(
                customer1Id,
                customer2Id,
                venue1Id,
                venue2Id,
                event1Id,
                event2Id,
                standardTicketId,
                vipTicketId,
                festivalTicketId
        );
    }

    // ==================================================
    // 2. Display Inserted Records
    // ==================================================

    private void displayInsertedData() throws SQLException {

        printSection("2. VERIFYING INSERTED DATA");

        System.out.println("\nCUSTOMERS");

        customerService.getAllCustomers()
                .forEach(System.out::println);

        System.out.println("\nVENUES");

        venueService.getAllVenues()
                .forEach(System.out::println);

        System.out.println("\nEVENTS");

        eventService.getAllEvents()
                .forEach(System.out::println);

        System.out.println("\nTICKET TYPES");

        ticketTypeService.getAllTicketTypes()
                .forEach(System.out::println);
    }

    // ==================================================
    // 3. Test Service Layer
    // ==================================================

    private void testServices(DemoData data) throws SQLException {

        printSection("3. TESTING SERVICE LAYER");

        // CustomerService
        System.out.println("\nCustomer lookup by ID: "
                + customerService.getCustomerById(data.customer1Id));

        System.out.println("Customer lookup by email: "
                + customerService.getCustomerByEmail("omar.demo@example.com"));

        System.out.println("Customer name search: "
                + customerService.searchCustomersByName("Omar"));

        // VenueService
        System.out.println("\nVenue lookup by ID: "
                + venueService.getVenueById(data.venue1Id));

        System.out.println("Venues in Cairo: "
                + venueService.getVenuesByCity("Cairo"));

        System.out.println("Can venue accommodate 500 people? "
                + venueService.canAccommodate(data.venue1Id, 500));

        // EventService
        System.out.println("\nEvent lookup by ID: "
                + eventService.getEventById(data.event1Id));

        System.out.println("Upcoming events: "
                + eventService.getUpcomingEvents());

        System.out.println("Conference events: "
                + eventService.getEventsByType(EventType.CONFERENCE));

        // TicketTypeService
        System.out.println("\nTicket types for first event: "
                + ticketTypeService.getTicketTypesByEventId(data.event1Id));

        System.out.println("Available standard tickets: "
                + ticketTypeService.getAvailableQuantity(data.standardTicketId));

        System.out.println("Average ticket price: "
                + ticketTypeService.getAverageTicketPrice());

        // Basic statistics
        System.out.println("\nCustomer count: "
                + customerService.getCustomerCount());

        System.out.println("Venue count: "
                + venueService.getVenueCount());

        System.out.println("Event count: "
                + eventService.getEventCount());

        System.out.println("Ticket type count: "
                + ticketTypeService.getTicketTypeCount());
    }

    // ==================================================
    // 4. Test Booking, Payment and Cancellation Workflows
    // ==================================================

    private void runBookingScenarios(DemoData data) throws SQLException {

        printSection("4. TESTING BUSINESS WORKFLOWS");

        // Scenario 1: Successful booking and payment
        Map<Integer, Integer> firstBookingTickets =
                new LinkedHashMap<>();

        firstBookingTickets.put(data.standardTicketId, 2);
        firstBookingTickets.put(data.vipTicketId, 1);

        int paidBookingId = bookingWorkflowService.createBooking(
                data.customer1Id,
                data.event1Id,
                firstBookingTickets
        );

        System.out.println("Booking created for successful payment. ID: "
                + paidBookingId);

        int paidPaymentId = paymentWorkflowService.processPayment(
                paidBookingId,
                PaymentMethod.CARD
        );

        System.out.println("Successful payment processed. Payment ID: "
                + paidPaymentId);

        // Scenario 2: Failed payment
        Map<Integer, Integer> secondBookingTickets =
                new LinkedHashMap<>();

        secondBookingTickets.put(data.festivalTicketId, 2);

        int failedBookingId = bookingWorkflowService.createBooking(
                data.customer2Id,
                data.event2Id,
                secondBookingTickets
        );

        System.out.println("Booking created for failed payment. ID: "
                + failedBookingId);

        int failedPaymentId = paymentWorkflowService.recordFailedPayment(
                failedBookingId,
                PaymentMethod.WALLET
        );

        System.out.println("Failed payment recorded. Payment ID: "
                + failedPaymentId);

        // Scenario 3: Confirmed booking
        Map<Integer, Integer> confirmedBookingTickets =
                new LinkedHashMap<>();

        confirmedBookingTickets.put(data.standardTicketId, 1);

        int confirmedBookingId = bookingWorkflowService.createBooking(
                data.customer2Id,
                data.event1Id,
                confirmedBookingTickets
        );

        int confirmedPaymentId = paymentWorkflowService.processPayment(
                confirmedBookingId,
                PaymentMethod.CASH
        );

        System.out.println("Another booking confirmed. Booking ID: "
                + confirmedBookingId
                + ", Payment ID: " + confirmedPaymentId);

        // Scenario 4: Cancel paid booking (refund)
        System.out.println("\nCancelling the paid booking to test refund handling...");

        cancellationWorkflowService.cancelBooking(paidBookingId);

        // Scenario 5: Cancel failed-payment booking
        System.out.println("Cancelling the failed-payment booking...");

        cancellationWorkflowService.cancelBooking(failedBookingId);

        // Verify booking statuses
        System.out.println("\nBOOKING STATUS VERIFICATION");

        System.out.println("Paid booking after cancellation: "
                + bookingService.getBookingById(paidBookingId)
                .getBookingStatus());

        System.out.println("Failed booking after cancellation: "
                + bookingService.getBookingById(failedBookingId)
                .getBookingStatus());

        System.out.println("Final confirmed booking: "
                + bookingService.getBookingById(confirmedBookingId)
                .getBookingStatus());

        // Verify payment statuses
        System.out.println("\nPAYMENT STATUS VERIFICATION");

        System.out.println("Payment for cancelled paid booking: "
                + paymentService.getPaymentByBookingId(paidBookingId)
                .getPaymentStatus());

        System.out.println("Payment for failed booking: "
                + paymentService.getPaymentByBookingId(failedBookingId)
                .getPaymentStatus());

        System.out.println("Payment for confirmed booking: "
                + paymentService.getPaymentByBookingId(confirmedBookingId)
                .getPaymentStatus());

        // Verify booking items and inventory
        System.out.println("\nBooking items for confirmed booking: "
                + bookingItemService.getBookingItemsByBookingId(confirmedBookingId));

        System.out.println("Ticket availability after cancellation: "
                + ticketTypeService.getAvailableQuantity(data.standardTicketId));
    }

    // ==================================================
    // 5. Generate Reports
    // ==================================================

    private void displayReports(DemoData data) throws SQLException {

        printSection("5. GENERATING SYSTEM REPORTS");

        // Booking Report
        System.out.println("\nBOOKING REPORT");

        System.out.println("Total bookings: "
                + bookingReportService.getTotalBookings());

        System.out.println("Pending bookings: "
                + bookingReportService.getBookingCountByStatus(
                BookingStatus.PENDING));

        System.out.println("Confirmed bookings: "
                + bookingReportService.getBookingCountByStatus(
                BookingStatus.CONFIRMED));

        System.out.println("Cancelled bookings: "
                + bookingReportService.getBookingCountByStatus(
                BookingStatus.CANCELLED));

        System.out.println("Total revenue: "
                + bookingReportService.getTotalRevenue());

        System.out.println("Tickets sold: "
                + bookingReportService.getTotalTicketsSold());

        System.out.println("Available tickets: "
                + bookingReportService.getTotalAvailableTickets());

        // Customer Report
        System.out.println("\nCUSTOMER REPORT");

        System.out.println("Total customers: "
                + customerReportService.getTotalCustomers());

        System.out.println("Active customers: "
                + customerReportService.getCustomerCountByStatus(
                CustomerStatus.ACTIVE));

        System.out.println("Bookings for customer " + data.customer1Id + ": "
                + customerReportService.getCustomerBookingCount(data.customer1Id));

        // Event Report
        System.out.println("\nEVENT REPORT");

        System.out.println("Total events: "
                + eventReportService.getTotalEvents());

        System.out.println("Scheduled events: "
                + eventReportService.getEventCountByStatus(
                EventStatus.SCHEDULED));

        System.out.println("Conference events: "
                + eventReportService.getEventCountByType(
                EventType.CONFERENCE));

        System.out.println("Tickets available for first event: "
                + eventReportService.getAvailableTicketsForEvent(data.event1Id));

        // Venue Report
        System.out.println("\nVENUE REPORT");

        System.out.println("Total venues: "
                + venueReportService.getTotalVenues());

        System.out.println("Combined venue capacity: "
                + venueReportService.getTotalVenueCapacity());

        System.out.println("Events at first venue: "
                + venueReportService.getEventCountAtVenue(data.venue1Id));

        // Payment Report
        System.out.println("\nPAYMENT REPORT");

        System.out.println("Total payments: "
                + paymentReportService.getTotalPayments());

        System.out.println("Paid payments: "
                + paymentReportService.getPaymentCountByStatus(
                PaymentStatus.PAID));

        System.out.println("Failed payments: "
                + paymentReportService.getPaymentCountByStatus(
                PaymentStatus.FAILED));

        System.out.println("Refunded payments: "
                + paymentReportService.getPaymentCountByStatus(
                PaymentStatus.REFUNDED));

        System.out.println("Total paid amount: "
                + paymentReportService.getTotalPaidAmount());

        System.out.println("Total refunded amount: "
                + paymentReportService.getTotalRefundedAmount());
    }

    private void printSection(String title) {

        System.out.println("\n\n====================================================");
        System.out.println(title);
        System.out.println("====================================================");
    }

    // Holds generated IDs to use them in later test scenarios
    private static class DemoData {

        private final int customer1Id;
        private final int customer2Id;

        private final int venue1Id;
        private final int venue2Id;

        private final int event1Id;
        private final int event2Id;

        private final int standardTicketId;
        private final int vipTicketId;
        private final int festivalTicketId;

        private DemoData(
                int customer1Id,
                int customer2Id,
                int venue1Id,
                int venue2Id,
                int event1Id,
                int event2Id,
                int standardTicketId,
                int vipTicketId,
                int festivalTicketId) {

            this.customer1Id = customer1Id;
            this.customer2Id = customer2Id;

            this.venue1Id = venue1Id;
            this.venue2Id = venue2Id;

            this.event1Id = event1Id;
            this.event2Id = event2Id;

            this.standardTicketId = standardTicketId;
            this.vipTicketId = vipTicketId;
            this.festivalTicketId = festivalTicketId;
        }
    }
}
