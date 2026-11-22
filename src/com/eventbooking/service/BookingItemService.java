
package com.eventbooking.service;

import com.eventbooking.dao.BookingDAO;
import com.eventbooking.dao.BookingItemDAO;
import com.eventbooking.model.enums.BookingStatus;
import com.eventbooking.model.Booking;
import com.eventbooking.model.BookingItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BookingItemService {

    private final Connection connection;
    private final BookingItemDAO bookingItemDAO;
    private final BookingDAO bookingDAO;

    public BookingItemService(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null.");
        }

        this.connection = connection;
        this.bookingItemDAO = new BookingItemDAO(connection);
        this.bookingDAO = new BookingDAO(connection);
    }

    // ==================== CRUD Operations ====================

    // Add Booking Item
    public int addBookingItem(BookingItem bookingItem) throws SQLException {

        validateBookingItem(bookingItem);

        return executeInTransaction(() -> {

            Booking booking = getPendingBooking(bookingItem.getBookingId());

            List<BookingItem> existingItems =
                    bookingItemDAO.getBookingItemsByBookingId(
                            bookingItem.getBookingId()
                    );

            boolean alreadyExists = existingItems.stream()
                    .anyMatch(item ->
                            item.getTicketTypeId().equals(
                                    bookingItem.getTicketTypeId()
                            )
                    );

            if (alreadyExists) {
                throw new IllegalStateException(
                        "This ticket type already exists in the booking."
                );
            }

            int bookingItemId =
                    bookingItemDAO.addBookingItem(bookingItem);

            updateBookingTotal(booking);

            return bookingItemId;
        });
    }

    // Get Booking Item By ID
    public BookingItem getBookingItemById(int bookingItemId)
            throws SQLException {

        if (bookingItemId <= 0) {
            throw new IllegalArgumentException(
                    "Booking item ID must be positive."
            );
        }

        return bookingItemDAO.getBookingItemById(bookingItemId);
    }

    // Get All Booking Items
    public List<BookingItem> getAllBookingItems()
            throws SQLException {

        return bookingItemDAO.getAllBookingItems();
    }

    // Get Items By Booking ID
    public List<BookingItem> getBookingItemsByBookingId(int bookingId)
            throws SQLException {

        if (bookingId <= 0) {
            throw new IllegalArgumentException(
                    "Booking ID must be positive."
            );
        }

        return bookingItemDAO.getBookingItemsByBookingId(bookingId);
    }

    // Get Items By Ticket Type
    public List<BookingItem> getBookingItemsByTicketTypeId(int ticketTypeId)
            throws SQLException {

        if (ticketTypeId <= 0) {
            throw new IllegalArgumentException(
                    "Ticket type ID must be positive."
            );
        }

        return bookingItemDAO.getBookingItemsByTicketTypeId(ticketTypeId);
    }

    // Update Booking Item
    public boolean updateBookingItem(BookingItem bookingItem)
            throws SQLException {

        validateBookingItem(bookingItem);

        if (bookingItem.getBookingItemId() == null ||
                bookingItem.getBookingItemId() <= 0) {

            throw new IllegalArgumentException(
                    "Booking item ID must be valid."
            );
        }

        return executeInTransaction(() -> {

            BookingItem existingItem =
                    bookingItemDAO.getBookingItemById(
                            bookingItem.getBookingItemId()
                    );

            if (existingItem == null) {
                return false;
            }

            if (!existingItem.getBookingId().equals(
                    bookingItem.getBookingId())) {

                throw new IllegalArgumentException(
                        "Cannot move an item to another booking."
                );
            }

            Booking booking = getPendingBooking(
                    existingItem.getBookingId()
            );

            List<BookingItem> items =
                    bookingItemDAO.getBookingItemsByBookingId(
                            booking.getBookingId()
                    );

            boolean duplicateTicketType = items.stream()
                    .anyMatch(item ->
                            !item.getBookingItemId().equals(
                                    bookingItem.getBookingItemId()
                            ) &&
                                    item.getTicketTypeId().equals(
                                            bookingItem.getTicketTypeId()
                                    )
                    );

            if (duplicateTicketType) {
                throw new IllegalStateException(
                        "This ticket type already exists in the booking."
                );
            }

            boolean updated =
                    bookingItemDAO.updateBookingItem(bookingItem);

            if (updated) {
                updateBookingTotal(booking);
            }

            return updated;
        });
    }

    // Delete Booking Item
    public boolean deleteBookingItem(int bookingItemId)
            throws SQLException {

        if (bookingItemId <= 0) {
            throw new IllegalArgumentException(
                    "Booking item ID must be positive."
            );
        }

        return executeInTransaction(() -> {

            BookingItem bookingItem =
                    bookingItemDAO.getBookingItemById(bookingItemId);

            if (bookingItem == null) {
                return false;
            }

            Booking booking = getPendingBooking(
                    bookingItem.getBookingId()
            );

            List<BookingItem> items =
                    bookingItemDAO.getBookingItemsByBookingId(
                            booking.getBookingId()
                    );

            if (items.size() <= 1) {
                throw new IllegalStateException(
                        "A booking must contain at least one item."
                );
            }

            boolean deleted =
                    bookingItemDAO.deleteBookingItem(bookingItemId);

            if (deleted) {
                updateBookingTotal(booking);
            }

            return deleted;
        });
    }

    // ==================== Business Logic ====================

    // Validate Booking Item
    private void validateBookingItem(BookingItem bookingItem) {

        if (bookingItem == null) {
            throw new IllegalArgumentException(
                    "Booking item cannot be null."
            );
        }

        if (bookingItem.getBookingId() == null ||
                bookingItem.getBookingId() <= 0) {

            throw new IllegalArgumentException(
                    "Booking ID must be positive."
            );
        }

        if (bookingItem.getTicketTypeId() == null ||
                bookingItem.getTicketTypeId() <= 0) {

            throw new IllegalArgumentException(
                    "Ticket type ID must be positive."
            );
        }

        if (bookingItem.getQuantity() == null ||
                bookingItem.getQuantity() <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        if (bookingItem.getUnitPrice() == null ||
                bookingItem.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Unit price must be greater than zero."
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
                    "Items can only be modified in pending bookings."
            );
        }

        return booking;
    }

    // Recalculate Booking Total
    private void updateBookingTotal(Booking booking)
            throws SQLException {

        List<BookingItem> items =
                bookingItemDAO.getBookingItemsByBookingId(
                        booking.getBookingId()
                );

        BigDecimal totalAmount = items.stream()
                .map(BookingItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        booking.setTotalAmount(totalAmount);

        boolean updated = bookingDAO.updateBooking(booking);

        if (!updated) {
            throw new SQLException(
                    "Failed to update booking total amount."
            );
        }
    }

    // ==================== Stream API Operations ====================

    // Sort Items By Subtotal
    public List<BookingItem> getBookingItemsSortedBySubtotal(
            int bookingId) throws SQLException {

        return getBookingItemsByBookingId(bookingId)
                .stream()
                .sorted(
                        Comparator.comparing(
                                BookingItem::getSubtotal
                        ).reversed()
                )
                .toList();
    }

    // Sort Items By Quantity
    public List<BookingItem> getBookingItemsSortedByQuantity(
            int bookingId) throws SQLException {

        return getBookingItemsByBookingId(bookingId)
                .stream()
                .sorted(
                        Comparator.comparing(
                                BookingItem::getQuantity
                        ).reversed()
                )
                .toList();
    }

    // Group Items By Ticket Type
    public Map<Integer, List<BookingItem>> getBookingItemsGroupedByTicketType()
            throws SQLException {

        return getAllBookingItems()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                BookingItem::getTicketTypeId
                        )
                );
    }

    // Get Total Ticket Quantity
    public int getTotalQuantityForBooking(int bookingId)
            throws SQLException {

        return getBookingItemsByBookingId(bookingId)
                .stream()
                .mapToInt(BookingItem::getQuantity)
                .sum();
    }

    // Get Total Booking Amount
    public BigDecimal getTotalAmountForBooking(int bookingId)
            throws SQLException {

        return getBookingItemsByBookingId(bookingId)
                .stream()
                .map(BookingItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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
