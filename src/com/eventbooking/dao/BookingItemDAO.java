
package com.eventbooking.dao;

import com.eventbooking.model.BookingItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingItemDAO {

    private final Connection connection;

    public BookingItemDAO(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null.");
        }

        this.connection = connection;
    }

    // Add Booking Item
    public int addBookingItem(BookingItem bookingItem) throws SQLException {
        if (bookingItem == null) {
            throw new IllegalArgumentException("Booking item cannot be null.");
        }

        String sql = """
                INSERT INTO booking_items
                (booking_id, ticket_type_id, quantity, unit_price, subtotal)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, bookingItem.getBookingId());
            statement.setInt(2, bookingItem.getTicketTypeId());
            statement.setInt(3, bookingItem.getQuantity());
            statement.setBigDecimal(4, bookingItem.getUnitPrice());
            statement.setBigDecimal(5, bookingItem.getSubtotal());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating booking item failed.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }

                throw new SQLException(
                        "Creating booking item failed, no ID obtained.");
            }
        }
    }

    // Get Booking Item By ID
    public BookingItem getBookingItemById(int bookingItemId)
            throws SQLException {

        if (bookingItemId <= 0) {
            throw new IllegalArgumentException(
                    "Booking item ID must be positive.");
        }

        String sql = """
                SELECT * FROM booking_items
                WHERE booking_item_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingItemId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToBookingItem(resultSet);
                }
            }
        }

        return null;
    }

    // Get All Booking Items
    public List<BookingItem> getAllBookingItems() throws SQLException {
        List<BookingItem> bookingItems = new ArrayList<>();

        String sql = "SELECT * FROM booking_items";

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                bookingItems.add(mapResultSetToBookingItem(resultSet));
            }
        }

        return bookingItems;
    }

    // Get Booking Items By Booking ID
    public List<BookingItem> getBookingItemsByBookingId(int bookingId)
            throws SQLException {

        if (bookingId <= 0) {
            throw new IllegalArgumentException("Booking ID must be positive.");
        }

        List<BookingItem> bookingItems = new ArrayList<>();

        String sql = "SELECT * FROM booking_items WHERE booking_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    bookingItems.add(mapResultSetToBookingItem(resultSet));
                }
            }
        }

        return bookingItems;
    }

    // Get Booking Items By Ticket Type ID
    public List<BookingItem> getBookingItemsByTicketTypeId(int ticketTypeId)
            throws SQLException {

        if (ticketTypeId <= 0) {
            throw new IllegalArgumentException(
                    "Ticket type ID must be positive.");
        }

        List<BookingItem> bookingItems = new ArrayList<>();

        String sql = "SELECT * FROM booking_items WHERE ticket_type_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, ticketTypeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    bookingItems.add(mapResultSetToBookingItem(resultSet));
                }
            }
        }

        return bookingItems;
    }

    // Update Booking Item
    public boolean updateBookingItem(BookingItem bookingItem)
            throws SQLException {

        if (bookingItem == null) {
            throw new IllegalArgumentException("Booking item cannot be null.");
        }

        if (bookingItem.getBookingItemId() == null
                || bookingItem.getBookingItemId() <= 0) {
            throw new IllegalArgumentException(
                    "Booking item ID must be positive.");
        }

        String sql = """
                UPDATE booking_items
                SET booking_id = ?,
                    ticket_type_id = ?,
                    quantity = ?,
                    unit_price = ?,
                    subtotal = ?
                WHERE booking_item_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingItem.getBookingId());
            statement.setInt(2, bookingItem.getTicketTypeId());
            statement.setInt(3, bookingItem.getQuantity());
            statement.setBigDecimal(4, bookingItem.getUnitPrice());
            statement.setBigDecimal(5, bookingItem.getSubtotal());
            statement.setInt(6, bookingItem.getBookingItemId());

            return statement.executeUpdate() > 0;
        }
    }

    // Delete Booking Item
    public boolean deleteBookingItem(int bookingItemId) throws SQLException {
        if (bookingItemId <= 0) {
            throw new IllegalArgumentException(
                    "Booking item ID must be positive.");
        }

        String sql = """
                DELETE FROM booking_items
                WHERE booking_item_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingItemId);

            return statement.executeUpdate() > 0;
        }
    }

    // ResultSet Mapping
    private BookingItem mapResultSetToBookingItem(ResultSet resultSet)
            throws SQLException {

        return new BookingItem(
                resultSet.getInt("booking_item_id"),
                resultSet.getInt("booking_id"),
                resultSet.getInt("ticket_type_id"),
                resultSet.getInt("quantity"),
                resultSet.getBigDecimal("unit_price"),
                resultSet.getBigDecimal("subtotal")
        );
    }
}
