
package com.eventbooking.workflow;

import com.eventbooking.dao.BookingDAO;
import com.eventbooking.dao.BookingItemDAO;
import com.eventbooking.dao.CustomerDAO;
import com.eventbooking.dao.EventDAO;
import com.eventbooking.dao.TicketTypeDAO;
import com.eventbooking.dao.VenueDAO;

import com.eventbooking.model.Booking;
import com.eventbooking.model.BookingItem;
import com.eventbooking.model.Customer;
import com.eventbooking.model.Event;
import com.eventbooking.model.TicketType;
import com.eventbooking.model.Venue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public class BookingWorkflowService {

    private final Connection connection;

    private final CustomerDAO customerDAO;
    private final EventDAO eventDAO;
    private final VenueDAO venueDAO;
    private final TicketTypeDAO ticketTypeDAO;
    private final BookingDAO bookingDAO;
    private final BookingItemDAO bookingItemDAO;

    public BookingWorkflowService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.connection = connection;

        this.customerDAO = new CustomerDAO(connection);
        this.eventDAO = new EventDAO(connection);
        this.venueDAO = new VenueDAO(connection);
        this.ticketTypeDAO = new TicketTypeDAO(connection);
        this.bookingDAO = new BookingDAO(connection);
        this.bookingItemDAO = new BookingItemDAO(connection);
    }

    // ==================== Booking Workflow ====================

    // Create Complete Booking
    public int createBooking(
            int customerId,
            int eventId,
            Map<Integer, Integer> ticketQuantities)
            throws SQLException {

        validateBookingRequest(
                customerId,
                eventId,
                ticketQuantities
        );

        return executeInTransaction(() -> {

            // 1. Validate Customer

            Customer customer =
                    customerDAO.getCustomerById(customerId);

            if (customer == null) {
                throw new IllegalArgumentException(
                        "Customer does not exist."
                );
            }

            if (!customer.isActive()) {
                throw new IllegalStateException(
                        "Customer is not active."
                );
            }

            // 2. Validate Event

            Event event = eventDAO.getEventById(eventId);

            if (event == null) {
                throw new IllegalArgumentException(
                        "Event does not exist."
                );
            }

            if (!event.isScheduled()) {
                throw new IllegalStateException(
                        "Event is not available for booking."
                );
            }

            if (!event.getStartDate().isAfter(
                    LocalDateTime.now())) {

                throw new IllegalStateException(
                        "Event has already started."
                );
            }

            // 3. Validate Venue

            Venue venue =
                    venueDAO.getVenueById(event.getVenueId());

            if (venue == null || !venue.isActive()) {
                throw new IllegalStateException(
                        "Venue is not available."
                );
            }

            // 4. Calculate Total Amount

            BigDecimal totalAmount = BigDecimal.ZERO;

            for (Map.Entry<Integer, Integer> entry
                    : ticketQuantities.entrySet()) {

                int ticketTypeId = entry.getKey();
                int quantity = entry.getValue();

                TicketType ticketType =
                        ticketTypeDAO.getTicketTypeById(
                                ticketTypeId
                        );

                if (ticketType == null) {
                    throw new IllegalArgumentException(
                            "Ticket type does not exist: "
                                    + ticketTypeId
                    );
                }

                if (!ticketType.getEventId().equals(eventId)) {
                    throw new IllegalArgumentException(
                            "Ticket type does not belong to this event."
                    );
                }

                int availableQuantity =
                        ticketType.getTotalQuantity()
                                - ticketType.getSoldQuantity();

                if (quantity > availableQuantity) {
                    throw new IllegalStateException(
                            "Insufficient tickets available for: "
                                    + ticketType.getTicketName()
                    );
                }

                totalAmount = totalAmount.add(
                        ticketType.getPrice().multiply(
                                BigDecimal.valueOf(quantity)
                        )
                );
            }

            // 5. Create Booking

            String bookingReference =
                    "BK-" + UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 24);

            Booking booking = new Booking(
                    customerId,
                    eventId,
                    bookingReference
            );

            int bookingId =
                    bookingDAO.addBooking(booking);

            // 6. Create Booking Items
            // 7. Update Sold Quantities

            for (Map.Entry<Integer, Integer> entry
                    : ticketQuantities.entrySet()) {

                int ticketTypeId = entry.getKey();
                int quantity = entry.getValue();

                TicketType ticketType =
                        ticketTypeDAO.getTicketTypeById(
                                ticketTypeId
                        );

                ticketType.setSoldQuantity(
                        ticketType.getSoldQuantity() + quantity
                );

                boolean updated =
                        ticketTypeDAO.updateTicketType(ticketType);

                if (!updated) {
                    throw new SQLException(
                            "Failed to update ticket quantity."
                    );
                }

                BookingItem bookingItem = new BookingItem(
                        bookingId,
                        ticketTypeId,
                        quantity,
                        ticketType.getPrice()
                );

                bookingItemDAO.addBookingItem(bookingItem);
            }

            // 8. Update Booking Total

            Booking savedBooking =
                    bookingDAO.getBookingById(bookingId);

            savedBooking.setTotalAmount(totalAmount);

            bookingDAO.updateBooking(savedBooking);

            return bookingId;
        });
    }

    // ==================== Validation ====================

    private void validateBookingRequest(
            int customerId,
            int eventId,
            Map<Integer, Integer> ticketQuantities) {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        if (eventId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid event ID."
            );
        }

        if (ticketQuantities == null ||
                ticketQuantities.isEmpty()) {

            throw new IllegalArgumentException(
                    "Booking must contain at least one ticket."
            );
        }

        for (Map.Entry<Integer, Integer> entry
                : ticketQuantities.entrySet()) {

            if (entry.getKey() == null ||
                    entry.getKey() <= 0) {

                throw new IllegalArgumentException(
                        "Invalid ticket type ID."
                );
            }

            if (entry.getValue() == null ||
                    entry.getValue() <= 0) {

                throw new IllegalArgumentException(
                        "Ticket quantity must be positive."
                );
            }
        }
    }

    // ==================== Transaction Management ====================

    private <T> T executeInTransaction(
            SqlOperation<T> operation)
            throws SQLException {

        boolean originalAutoCommit = connection.getAutoCommit();

        try {

            connection.setAutoCommit(false);

            T result = operation.execute();

            connection.commit();

            return result;

        } catch (SQLException | RuntimeException exception) {

            try {
                connection.rollback();

            } catch (SQLException rollbackException) {

                exception.addSuppressed(rollbackException);
            }

            throw exception;

        } finally {

            connection.setAutoCommit(originalAutoCommit);
        }
    }

    // Define SQL Operation

    @FunctionalInterface
    private interface SqlOperation<T> {

        T execute() throws SQLException;
    }
}
