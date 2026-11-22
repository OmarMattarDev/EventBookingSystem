
package com.eventbooking.service;

import com.eventbooking.dao.BookingDAO;
import com.eventbooking.model.Booking;
import com.eventbooking.model.enums.BookingStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BookingService {

    private final BookingDAO bookingDAO;

    public BookingService(Connection connection) {
        this.bookingDAO = new BookingDAO(connection);
    }

    // ==================== CRUD OPERATIONS ====================

    // Add Booking
    public int addBooking(Booking booking) throws SQLException {

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking cannot be null.");
        }

        if (booking.getCustomerId() == null ||
                booking.getCustomerId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        if (booking.getEventId() == null ||
                booking.getEventId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid event ID.");
        }

        return bookingDAO.addBooking(booking);
    }

    // Get Booking By ID
    public Booking getBookingById(int bookingId) throws SQLException {

        if (bookingId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking ID.");
        }

        return bookingDAO.getBookingById(bookingId);
    }

    // Get Booking By Reference
    public Booking getBookingByReference(String bookingReference)
            throws SQLException {

        if (bookingReference == null ||
                bookingReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Booking reference cannot be blank.");
        }

        return bookingDAO.getBookingByReference(
                bookingReference.trim());
    }

    // Get All Bookings
    public List<Booking> getAllBookings() throws SQLException {
        return bookingDAO.getAllBookings();
    }

    // Get Bookings By Customer ID
    public List<Booking> getBookingsByCustomerId(int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        return bookingDAO.getBookingsByCustomerId(customerId);
    }

    // Get Bookings By Event ID
    public List<Booking> getBookingsByEventId(int eventId)
            throws SQLException {

        if (eventId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid event ID.");
        }

        return bookingDAO.getBookingsByEventId(eventId);
    }

    // Get Bookings By Status
    public List<Booking> getBookingsByStatus(BookingStatus status)
            throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Status cannot be null.");
        }

        return bookingDAO.getBookingsByStatus(status);
    }

    // Update Booking
    public boolean updateBooking(Booking booking) throws SQLException {

        if (booking == null ||
                booking.getBookingId() == null ||
                booking.getBookingId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking.");
        }

        Booking existingBooking =
                getBookingById(booking.getBookingId());

        if (existingBooking == null) {
            return false;
        }

        return bookingDAO.updateBooking(booking);
    }

    // Delete Booking
    public boolean deleteBooking(int bookingId) throws SQLException {

        if (bookingId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking ID.");
        }

        Booking booking = getBookingById(bookingId);

        if (booking == null) {
            return false;
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bookings can be deleted.");
        }

        return bookingDAO.deleteBooking(bookingId);
    }

    // ==================== BUSINESS OPERATIONS ====================

    // Cancel Pending Booking
    public boolean cancelPendingBooking(int bookingId)
            throws SQLException {

        Booking booking = getBookingById(bookingId);

        if (booking == null) {
            return false;
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bookings can be cancelled "
                            + "using this operation.");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);

        return bookingDAO.updateBooking(booking);
    }

    // ==================== STREAM API OPERATIONS ====================

    // Get Bookings Sorted By Date
    public List<Booking> getBookingsSortedByDate()
            throws SQLException {

        return getAllBookings()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Booking::getBookingDate
                        ).reversed()
                )
                .toList();
    }

    // Get Bookings Sorted By Total Amount
    public List<Booking> getBookingsSortedByAmount()
            throws SQLException {

        return getAllBookings()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Booking::getTotalAmount
                        ).reversed()
                )
                .toList();
    }

    // Get Bookings By Minimum Amount
    public List<Booking> getBookingsByMinimumAmount(
            java.math.BigDecimal minimumAmount)
            throws SQLException {

        if (minimumAmount == null ||
                minimumAmount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Invalid minimum amount.");
        }

        return getAllBookings()
                .stream()
                .filter(booking ->
                        booking.getTotalAmount()
                                .compareTo(minimumAmount) >= 0)
                .toList();
    }

    // Group Bookings By Status
    public Map<BookingStatus, List<Booking>> groupBookingsByStatus()
            throws SQLException {

        return getAllBookings()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Booking::getBookingStatus)
                );
    }

    // Get Booking Count By Status
    public Map<BookingStatus, Long> getBookingCountByStatus()
            throws SQLException {

        return getAllBookings()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Booking::getBookingStatus,
                                Collectors.counting()
                        )
                );
    }

    // Group Bookings By Customer
    public Map<Integer, List<Booking>> groupBookingsByCustomer()
            throws SQLException {

        return getAllBookings()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Booking::getCustomerId)
                );
    }

    // ==================== STATISTICS ====================

    // Get Total Bookings Count
    public int getBookingCount() throws SQLException {
        return getAllBookings().size();
    }

    // Get Pending Bookings Count
    public long getPendingBookingCount() throws SQLException {

        return getAllBookings()
                .stream()
                .filter(booking ->
                        booking.getBookingStatus() ==
                                BookingStatus.PENDING)
                .count();
    }

    // Get Confirmed Bookings Count
    public long getConfirmedBookingCount() throws SQLException {

        return getAllBookings()
                .stream()
                .filter(booking ->
                        booking.getBookingStatus() ==
                                BookingStatus.CONFIRMED)
                .count();
    }

    // Get Canceled Bookings Count
    public long getCancelledBookingCount() throws SQLException {

        return getAllBookings()
                .stream()
                .filter(booking ->
                        booking.getBookingStatus() ==
                                BookingStatus.CANCELLED)
                .count();
    }

}
