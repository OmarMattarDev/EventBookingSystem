
package com.eventbooking.workflow;

import com.eventbooking.dao.BookingDAO;
import com.eventbooking.dao.BookingItemDAO;
import com.eventbooking.dao.PaymentDAO;
import com.eventbooking.dao.TicketTypeDAO;

import com.eventbooking.model.Booking;
import com.eventbooking.model.BookingItem;
import com.eventbooking.model.Payment;
import com.eventbooking.model.TicketType;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CancellationWorkflowService {

    private final Connection connection;

    private final BookingDAO bookingDAO;
    private final BookingItemDAO bookingItemDAO;
    private final PaymentDAO paymentDAO;
    private final TicketTypeDAO ticketTypeDAO;

    public CancellationWorkflowService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.connection = connection;

        this.bookingDAO = new BookingDAO(connection);
        this.bookingItemDAO = new BookingItemDAO(connection);
        this.paymentDAO = new PaymentDAO(connection);
        this.ticketTypeDAO = new TicketTypeDAO(connection);
    }

    // ==================== Cancellation Workflow ====================

    // Cancel Booking

    public void cancelBooking(int bookingId) throws SQLException {

        if (bookingId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking ID."
            );
        }

        executeInTransaction(() -> {

            // 1. Get Booking

            Booking booking = bookingDAO.getBookingById(bookingId);

            if (booking == null) {
                throw new IllegalArgumentException(
                        "Booking does not exist."
                );
            }

            // 2. Validate Booking Status

            if (booking.isCancelled()) {
                throw new IllegalStateException(
                        "Booking is already cancelled."
                );
            }

            // 3. Get Booking Items

            List<BookingItem> bookingItems =
                    bookingItemDAO.getBookingItemsByBookingId(
                            bookingId
                    );

            if (bookingItems.isEmpty()) {
                throw new IllegalStateException(
                        "Booking has no items."
                );
            }

            // 4. Restore Ticket Quantities

            for (BookingItem bookingItem : bookingItems) {

                TicketType ticketType =
                        ticketTypeDAO.getTicketTypeById(
                                bookingItem.getTicketTypeId()
                        );

                if (ticketType == null) {
                    throw new SQLException(
                            "Ticket type does not exist."
                    );
                }

                int currentSoldQuantity =
                        ticketType.getSoldQuantity();

                int bookingQuantity =
                        bookingItem.getQuantity();

                if (currentSoldQuantity < bookingQuantity) {
                    throw new IllegalStateException(
                            "Invalid sold quantity for ticket type: "
                                    + ticketType.getTicketTypeId()
                    );
                }

                ticketType.setSoldQuantity(
                        currentSoldQuantity - bookingQuantity
                );

                boolean ticketUpdated =
                        ticketTypeDAO.updateTicketType(ticketType);

                if (!ticketUpdated) {
                    throw new SQLException(
                            "Failed to restore ticket quantity."
                    );
                }
            }

            // 5. Process Payment Refund If Exists

            Payment payment =
                    paymentDAO.getPaymentByBookingId(bookingId);

            if (payment != null) {

                if (payment.isPaid()) {

                    payment.refund();

                } else if (payment.isPending()) {

                    payment.markAsFailed();

                } else if (payment.isRefunded()) {

                    throw new IllegalStateException(
                            "Payment has already been refunded."
                    );
                }

                boolean paymentUpdated =
                        paymentDAO.updatePayment(payment);

                if (!paymentUpdated) {
                    throw new SQLException(
                            "Failed to update payment status."
                    );
                }
            }

            // 6. Cancel Booking

            booking.cancel();

            boolean bookingUpdated =
                    bookingDAO.updateBooking(booking);

            if (!bookingUpdated) {
                throw new SQLException(
                        "Failed to cancel booking."
                );
            }

            return null;
        });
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
