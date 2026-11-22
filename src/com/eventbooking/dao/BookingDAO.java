
package com.eventbooking.dao;

import com.eventbooking.model.Booking;
import com.eventbooking.model.enums.BookingStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    private final Connection connection;

    public BookingDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null.");
        }

        this.connection = connection;
    }

    // Add Booking
    public int addBooking(Booking booking) throws SQLException {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null.");
        }

        String sql = """
                INSERT INTO bookings
                (customer_id, event_id, booking_reference)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, booking.getCustomerId());
            statement.setInt(2, booking.getEventId());
            statement.setString(3, booking.getBookingReference());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating booking failed.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }

                throw new SQLException("Creating booking failed, no ID obtained.");
            }
        }
    }

    // Get Booking By ID
    public Booking getBookingById(int bookingId) throws SQLException {
        if (bookingId <= 0) {
            throw new IllegalArgumentException("Booking ID must be positive.");
        }

        String sql = "SELECT * FROM bookings WHERE booking_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToBooking(resultSet);
                }
            }
        }

        return null;
    }

    //Get Booking By Booking Reference
    public Booking getBookingByReference(String bookingReference)
            throws SQLException {

        if (bookingReference == null || bookingReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Booking reference cannot be null or blank.");
        }

        String sql = "SELECT * FROM bookings WHERE booking_reference = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, bookingReference);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToBooking(resultSet);
                }
            }
        }

        return null;
    }

    // Get All Bookings
    public List<Booking> getAllBookings() throws SQLException {
        List<Booking> bookings = new ArrayList<>();

        String sql = "SELECT * FROM bookings";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                bookings.add(mapResultSetToBooking(resultSet));
            }
        }

        return bookings;
    }

    // Get Bookings By Customer ID
    public List<Booking> getBookingsByCustomerId(int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Customer ID must be positive.");
        }

        List<Booking> bookings = new ArrayList<>();

        String sql = "SELECT * FROM bookings WHERE customer_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    bookings.add(mapResultSetToBooking(resultSet));
                }
            }
        }

        return bookings;
    }

    // Get Bookings By Event ID
    public List<Booking> getBookingsByEventId(int eventId)
            throws SQLException {

        if (eventId <= 0) {
            throw new IllegalArgumentException("Event ID must be positive.");
        }

        List<Booking> bookings = new ArrayList<>();

        String sql = "SELECT * FROM bookings WHERE event_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    bookings.add(mapResultSetToBooking(resultSet));
                }
            }
        }

        return bookings;
    }

    //Get Bookings By Booking Status
    public List<Booking> getBookingsByStatus(BookingStatus status)
            throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException("Booking status cannot be null.");
        }

        List<Booking> bookings = new ArrayList<>();

        String sql = "SELECT * FROM bookings WHERE booking_status = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    bookings.add(mapResultSetToBooking(resultSet));
                }
            }
        }

        return bookings;
    }

    // Update Booking
    public boolean updateBooking(Booking booking) throws SQLException {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null.");
        }

        if (booking.getBookingId() == null || booking.getBookingId() <= 0) {
            throw new IllegalArgumentException("Booking ID must be positive.");
        }

        String sql = """
                UPDATE bookings
                SET customer_id = ?,
                    event_id = ?,
                    booking_reference = ?,
                    total_amount = ?,
                    booking_status = ?
                WHERE booking_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, booking.getCustomerId());
            statement.setInt(2, booking.getEventId());
            statement.setString(3, booking.getBookingReference());
            statement.setBigDecimal(4, booking.getTotalAmount());
            statement.setString(5, booking.getBookingStatus().name());
            statement.setInt(6, booking.getBookingId());

            return statement.executeUpdate() > 0;
        }
    }

    // Delete Booking
    public boolean deleteBooking(int bookingId) throws SQLException {
        if (bookingId <= 0) {
            throw new IllegalArgumentException("Booking ID must be positive.");
        }

        String sql = "DELETE FROM bookings WHERE booking_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);

            return statement.executeUpdate() > 0;
        }
    }

    // ResultSet Mapping
    private Booking mapResultSetToBooking(ResultSet resultSet)
            throws SQLException {

        Timestamp bookingTimestamp = resultSet.getTimestamp("booking_date");

        if (bookingTimestamp == null) {
            throw new SQLException("Booking date cannot be null.");
        }

        return new Booking(
                resultSet.getInt("booking_id"),
                resultSet.getInt("customer_id"),
                resultSet.getInt("event_id"),
                resultSet.getString("booking_reference"),
                bookingTimestamp.toLocalDateTime(),
                resultSet.getBigDecimal("total_amount"),
                BookingStatus.valueOf(
                        resultSet.getString("booking_status"))
        );
    }
}
