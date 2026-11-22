
package com.eventbooking.dao;

import com.eventbooking.model.Payment;
import com.eventbooking.model.enums.PaymentMethod;
import com.eventbooking.model.enums.PaymentStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    private final Connection connection;

    public PaymentDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null.");
        }

        this.connection = connection;
    }

    // Add Payment
    public int addPayment(Payment payment) throws SQLException {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }

        String sql = """
                INSERT INTO payments
                (booking_id, payment_method, amount)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, payment.getBookingId());
            statement.setString(2, payment.getPaymentMethod().name());
            statement.setBigDecimal(3, payment.getAmount());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating payment failed.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }

                throw new SQLException(
                        "Creating payment failed, no ID obtained.");
            }
        }
    }

    // Get Payment By ID
    public Payment getPaymentById(int paymentId) throws SQLException {
        if (paymentId <= 0) {
            throw new IllegalArgumentException("Payment ID must be positive.");
        }

        String sql = "SELECT * FROM payments WHERE payment_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, paymentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToPayment(resultSet);
                }
            }
        }

        return null;
    }

    // Get Payment By Booking ID
    public Payment getPaymentByBookingId(int bookingId) throws SQLException {
        if (bookingId <= 0) {
            throw new IllegalArgumentException("Booking ID must be positive.");
        }

        String sql = "SELECT * FROM payments WHERE booking_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToPayment(resultSet);
                }
            }
        }

        return null;
    }

    // Get Payment By Payment Reference
    public Payment getPaymentByReference(String paymentReference)
            throws SQLException {

        if (paymentReference == null || paymentReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Payment reference cannot be null or blank.");
        }

        String sql = """
                SELECT * FROM payments
                WHERE payment_reference = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, paymentReference);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToPayment(resultSet);
                }
            }
        }

        return null;
    }

    // Get All Payments
    public List<Payment> getAllPayments() throws SQLException {
        List<Payment> payments = new ArrayList<>();

        String sql = "SELECT * FROM payments";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                payments.add(mapResultSetToPayment(resultSet));
            }
        }

        return payments;
    }

    // Get Payments By Payment Status
    public List<Payment> getPaymentsByStatus(PaymentStatus status)
            throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException("Payment status cannot be null.");
        }

        List<Payment> payments = new ArrayList<>();

        String sql = "SELECT * FROM payments WHERE payment_status = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    payments.add(mapResultSetToPayment(resultSet));
                }
            }
        }

        return payments;
    }

    // Get Payments By Payment Method
    public List<Payment> getPaymentsByMethod(PaymentMethod method)
            throws SQLException {

        if (method == null) {
            throw new IllegalArgumentException("Payment method cannot be null.");
        }

        List<Payment> payments = new ArrayList<>();

        String sql = "SELECT * FROM payments WHERE payment_method = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, method.name());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    payments.add(mapResultSetToPayment(resultSet));
                }
            }
        }

        return payments;
    }

    // Update Payment
    public boolean updatePayment(Payment payment) throws SQLException {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }

        if (payment.getPaymentId() == null || payment.getPaymentId() <= 0) {
            throw new IllegalArgumentException("Payment ID must be positive.");
        }

        String sql = """
                UPDATE payments
                SET booking_id = ?,
                    payment_method = ?,
                    payment_status = ?,
                    amount = ?,
                    payment_reference = ?,
                    payment_date = ?
                WHERE payment_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, payment.getBookingId());
            statement.setString(2, payment.getPaymentMethod().name());
            statement.setString(3, payment.getPaymentStatus().name());
            statement.setBigDecimal(4, payment.getAmount());
            statement.setString(5, payment.getPaymentReference());

            if (payment.getPaymentDate() == null) {
                statement.setNull(6, Types.TIMESTAMP);
            } else {
                statement.setTimestamp(
                        6, Timestamp.valueOf(payment.getPaymentDate()));
            }

            statement.setInt(7, payment.getPaymentId());

            return statement.executeUpdate() > 0;
        }
    }

    // Delete Payment
    public boolean deletePayment(int paymentId) throws SQLException {
        if (paymentId <= 0) {
            throw new IllegalArgumentException("Payment ID must be positive.");
        }

        String sql = "DELETE FROM payments WHERE payment_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, paymentId);

            return statement.executeUpdate() > 0;
        }
    }

    // ResultSet Mapping
    private Payment mapResultSetToPayment(ResultSet resultSet)
            throws SQLException {

        Timestamp paymentTimestamp = resultSet.getTimestamp("payment_date");

        return new Payment(
                resultSet.getInt("payment_id"),
                resultSet.getInt("booking_id"),
                PaymentMethod.valueOf(
                        resultSet.getString("payment_method")),
                PaymentStatus.valueOf(
                        resultSet.getString("payment_status")),
                resultSet.getBigDecimal("amount"),
                resultSet.getString("payment_reference"),
                paymentTimestamp == null
                        ? null
                        : paymentTimestamp.toLocalDateTime()
        );
    }
}
