
package com.eventbooking.workflow;

import com.eventbooking.dao.BookingDAO;
import com.eventbooking.dao.PaymentDAO;

import com.eventbooking.model.Booking;
import com.eventbooking.model.Payment;

import com.eventbooking.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

public class PaymentWorkflowService {

    private final Connection connection;

    private final BookingDAO bookingDAO;
    private final PaymentDAO paymentDAO;

    public PaymentWorkflowService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException(
                    "Connection cannot be null."
            );
        }

        this.connection = connection;

        this.bookingDAO = new BookingDAO(connection);
        this.paymentDAO = new PaymentDAO(connection);
    }

    // ==================== Payment Workflow ====================

    // Process Successful Payment

    public int processPayment(
            int bookingId,
            PaymentMethod paymentMethod)
            throws SQLException {

        validatePaymentRequest(bookingId, paymentMethod);

        return executeInTransaction(() -> {

            // 1. Get Booking

            Booking booking = getPendingBooking(bookingId);

            // 2. Validate Booking Amount

            BigDecimal amount = booking.getTotalAmount();

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalStateException(
                        "Booking amount must be greater than zero."
                );
            }

            // 3. Check Existing Payment

            Payment existingPayment =
                    paymentDAO.getPaymentByBookingId(bookingId);

            if (existingPayment != null) {
                throw new IllegalStateException(
                        "A payment already exists for this booking."
                );
            }

            // 4. Create Pending Payment

            Payment payment = new Payment(
                    bookingId,
                    paymentMethod,
                    amount
            );

            int paymentId = paymentDAO.addPayment(payment);

            // 5. Retrieve Saved Payment

            Payment savedPayment =
                    paymentDAO.getPaymentById(paymentId);

            if (savedPayment == null) {
                throw new SQLException(
                        "Failed to retrieve created payment."
                );
            }

            // 6. Mark Payment As Paid

            String paymentReference =
                    generatePaymentReference();

            savedPayment.markAsPaid(paymentReference);

            boolean paymentUpdated =
                    paymentDAO.updatePayment(savedPayment);

            if (!paymentUpdated) {
                throw new SQLException(
                        "Failed to update payment status."
                );
            }

            // 7. Confirm Booking

            booking.confirm();

            boolean bookingUpdated =
                    bookingDAO.updateBooking(booking);

            if (!bookingUpdated) {
                throw new SQLException(
                        "Failed to confirm booking."
                );
            }

            return paymentId;
        });
    }

    // Record Failed Payment

    public int recordFailedPayment(
            int bookingId,
            PaymentMethod paymentMethod)
            throws SQLException {

        validatePaymentRequest(bookingId, paymentMethod);

        return executeInTransaction(() -> {

            // 1. Get Pending Booking

            Booking booking = getPendingBooking(bookingId);

            // 2. Validate Booking Amount

            BigDecimal amount = booking.getTotalAmount();

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalStateException(
                        "Booking amount must be greater than zero."
                );
            }

            // 3. Check Existing Payment

            Payment existingPayment =
                    paymentDAO.getPaymentByBookingId(bookingId);

            if (existingPayment != null) {
                throw new IllegalStateException(
                        "A payment already exists for this booking."
                );
            }

            // 4. Create Pending Payment

            Payment payment = new Payment(
                    bookingId,
                    paymentMethod,
                    amount
            );

            int paymentId = paymentDAO.addPayment(payment);

            // 5. Retrieve Saved Payment

            Payment savedPayment =
                    paymentDAO.getPaymentById(paymentId);

            if (savedPayment == null) {
                throw new SQLException(
                        "Failed to retrieve created payment."
                );
            }

            // 6. Mark Payment As Failed

            savedPayment.markAsFailed();

            boolean paymentUpdated =
                    paymentDAO.updatePayment(savedPayment);

            if (!paymentUpdated) {
                throw new SQLException(
                        "Failed to update payment status."
                );
            }

            return paymentId;
        });
    }

    // ==================== Validation ====================

    private void validatePaymentRequest(
            int bookingId,
            PaymentMethod paymentMethod) {

        if (bookingId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking ID."
            );
        }

        if (paymentMethod == null) {
            throw new IllegalArgumentException(
                    "Payment method cannot be null."
            );
        }
    }

    // Get Pending Booking

    private Booking getPendingBooking(int bookingId)
            throws SQLException {

        Booking booking = bookingDAO.getBookingById(bookingId);

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking does not exist."
            );
        }

        if (!booking.isPending()) {
            throw new IllegalStateException(
                    "Payment can only be processed for pending bookings."
            );
        }

        return booking;
    }

    // Generate Payment Reference

    private String generatePaymentReference() {

        return "PAY-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 24);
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
