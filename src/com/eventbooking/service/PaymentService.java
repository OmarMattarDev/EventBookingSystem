
package com.eventbooking.service;

import com.eventbooking.dao.BookingDAO;
import com.eventbooking.dao.PaymentDAO;
import com.eventbooking.model.Booking;
import com.eventbooking.model.Payment;
import com.eventbooking.model.enums.BookingStatus;
import com.eventbooking.model.enums.PaymentMethod;
import com.eventbooking.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PaymentService {

    private final Connection connection;
    private final PaymentDAO paymentDAO;
    private final BookingDAO bookingDAO;

    public PaymentService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null.");
        }

        this.connection = connection;
        this.paymentDAO = new PaymentDAO(connection);
        this.bookingDAO = new BookingDAO(connection);
    }

    // ==================== CRUD Operations ====================

    // Add Payment
    public int addPayment(Payment payment) throws SQLException {

        validatePayment(payment);

        return executeInTransaction(() -> {

            Booking booking = getPendingBooking(payment.getBookingId());

            if (payment.getAmount().compareTo(booking.getTotalAmount()) != 0) {
                throw new IllegalArgumentException(
                        "Payment amount must equal booking total amount."
                );
            }

            Payment existingPayment =
                    paymentDAO.getPaymentByBookingId(payment.getBookingId());

            if (existingPayment != null) {
                throw new IllegalStateException(
                        "A payment already exists for this booking."
                );
            }

            return paymentDAO.addPayment(payment);
        });
    }

    // Get Payment By ID
    public Payment getPaymentById(int paymentId) throws SQLException {

        if (paymentId <= 0) {
            throw new IllegalArgumentException(
                    "Payment ID must be positive."
            );
        }

        return paymentDAO.getPaymentById(paymentId);
    }

    // Get Payment By Booking ID
    public Payment getPaymentByBookingId(int bookingId)
            throws SQLException {

        if (bookingId <= 0) {
            throw new IllegalArgumentException(
                    "Booking ID must be positive."
            );
        }

        return paymentDAO.getPaymentByBookingId(bookingId);
    }

    // Get Payment By Reference
    public Payment getPaymentByReference(String paymentReference)
            throws SQLException {

        if (paymentReference == null || paymentReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Payment reference cannot be empty."
            );
        }

        return paymentDAO.getPaymentByReference(paymentReference);
    }

    // Get All Payments
    public List<Payment> getAllPayments() throws SQLException {

        return paymentDAO.getAllPayments();
    }

    // Get Payments By Status
    public List<Payment> getPaymentsByStatus(PaymentStatus paymentStatus)
            throws SQLException {

        if (paymentStatus == null) {
            throw new IllegalArgumentException(
                    "Payment status cannot be null."
            );
        }

        return paymentDAO.getPaymentsByStatus(paymentStatus);
    }

    // Get Payments By Method
    public List<Payment> getPaymentsByMethod(PaymentMethod paymentMethod)
            throws SQLException {

        if (paymentMethod == null) {
            throw new IllegalArgumentException(
                    "Payment method cannot be null."
            );
        }

        return paymentDAO.getPaymentsByMethod(paymentMethod);
    }

    // Update Payment
    public boolean updatePayment(Payment payment) throws SQLException {

        validatePayment(payment);

        if (payment.getPaymentId() == null ||
                payment.getPaymentId() <= 0) {

            throw new IllegalArgumentException(
                    "Payment ID must be valid."
            );
        }

        return executeInTransaction(() -> {

            Payment existingPayment =
                    paymentDAO.getPaymentById(payment.getPaymentId());

            if (existingPayment == null) {
                return false;
            }

            if (!existingPayment.isPending()) {
                throw new IllegalStateException(
                        "Only pending payments can be updated."
                );
            }

            if (!existingPayment.getBookingId().equals(
                    payment.getBookingId())) {

                throw new IllegalArgumentException(
                        "Cannot move a payment to another booking."
                );
            }

            Booking booking = getPendingBooking(payment.getBookingId());

            if (payment.getAmount().compareTo(booking.getTotalAmount()) != 0) {
                throw new IllegalArgumentException(
                        "Payment amount must equal booking total amount."
                );
            }

            return paymentDAO.updatePayment(payment);
        });
    }

    // Delete Payment
    public boolean deletePayment(int paymentId) throws SQLException {

        if (paymentId <= 0) {
            throw new IllegalArgumentException(
                    "Payment ID must be positive."
            );
        }

        return executeInTransaction(() -> {

            Payment payment = paymentDAO.getPaymentById(paymentId);

            if (payment == null) {
                return false;
            }

            if (!payment.isPending()) {
                throw new IllegalStateException(
                        "Only pending payments can be deleted."
                );
            }

            getPendingBooking(payment.getBookingId());

            return paymentDAO.deletePayment(paymentId);
        });
    }

    // ==================== Business Logic ====================

    // Validate Payment
    private void validatePayment(Payment payment) {

        if (payment == null) {
            throw new IllegalArgumentException(
                    "Payment cannot be null."
            );
        }

        if (payment.getBookingId() == null ||
                payment.getBookingId() <= 0) {

            throw new IllegalArgumentException(
                    "Booking ID must be positive."
            );
        }

        if (payment.getPaymentMethod() == null) {
            throw new IllegalArgumentException(
                    "Payment method cannot be null."
            );
        }

        if (payment.getAmount() == null ||
                payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero."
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

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Payment can only be managed for pending bookings."
            );
        }

        return booking;
    }

    // Mark Payment As Failed
    public boolean markPaymentAsFailed(int paymentId)
            throws SQLException {

        if (paymentId <= 0) {
            throw new IllegalArgumentException(
                    "Payment ID must be positive."
            );
        }

        return executeInTransaction(() -> {

            Payment payment = paymentDAO.getPaymentById(paymentId);

            if (payment == null) {
                return false;
            }

            if (!payment.isPending()) {
                throw new IllegalStateException(
                        "Only pending payments can be marked as failed."
                );
            }

            payment.markAsFailed();

            return paymentDAO.updatePayment(payment);
        });
    }

    // ==================== Stream API Operations ====================

    // Sort Payments By Amount
    public List<Payment> getPaymentsSortedByAmount()
            throws SQLException {

        return getAllPayments()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Payment::getAmount
                        ).reversed()
                )
                .toList();
    }

    // Sort Payments By Date
    public List<Payment> getPaymentsSortedByDate()
            throws SQLException {

        return getAllPayments()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Payment::getPaymentDate
                        ).reversed()
                )
                .toList();
    }

    // Group Payments By Method
    public Map<PaymentMethod, List<Payment>> getPaymentsGroupedByMethod()
            throws SQLException {

        return getAllPayments()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Payment::getPaymentMethod
                        )
                );
    }

    // Group Payments By Status
    public Map<PaymentStatus, List<Payment>> getPaymentsGroupedByStatus()
            throws SQLException {

        return getAllPayments()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Payment::getPaymentStatus
                        )
                );
    }

    // Count Payments By Status
    public Map<PaymentStatus, Long> getPaymentCountByStatus()
            throws SQLException {

        return getAllPayments()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Payment::getPaymentStatus,
                                Collectors.counting()
                        )
                );
    }

    // Get Total Paid Amount
    public BigDecimal getTotalPaidAmount() throws SQLException {

        return getPaymentsByStatus(PaymentStatus.PAID)
                .stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Get Total Amount By Status
    public Map<PaymentStatus, BigDecimal> getTotalAmountByStatus()
            throws SQLException {

        return getAllPayments()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Payment::getPaymentStatus,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        Payment::getAmount,
                                        BigDecimal::add
                                )
                        )
                );
    }

    // Get Total Payment Count
    public int getTotalPaymentCount() throws SQLException {

        return getAllPayments().size();
    }

    // ==================== Transaction Management ====================

    // Execute Database Transaction
    private <T> T executeInTransaction(SqlOperation<T> operation)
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
