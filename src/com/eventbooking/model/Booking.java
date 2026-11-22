
package com.eventbooking.model;

import com.eventbooking.model.enums.BookingStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

public class Booking {

    // Fields
    private Integer bookingId;
    private Integer customerId;
    private Integer eventId;
    private String bookingReference;
    private LocalDateTime bookingDate;
    private BigDecimal totalAmount;
    private BookingStatus bookingStatus;

    // Constructor for new bookings
    public Booking(Integer customerId, Integer eventId,
                   String bookingReference) {

        setCustomerId(customerId);
        setEventId(eventId);
        setBookingReference(bookingReference);

        this.bookingDate = LocalDateTime.now();
        this.totalAmount = BigDecimal.ZERO.setScale(2);
        this.bookingStatus = BookingStatus.PENDING;
    }

    // Constructor for database mapping
    public Booking(Integer bookingId, Integer customerId,
                   Integer eventId, String bookingReference,
                   LocalDateTime bookingDate, BigDecimal totalAmount,
                   BookingStatus bookingStatus) {

        if (bookingId == null || bookingId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking ID.");
        }

        this.bookingId = bookingId;

        setCustomerId(customerId);
        setEventId(eventId);
        setBookingReference(bookingReference);

        validateBookingDate(bookingDate);
        this.bookingDate = bookingDate;

        setTotalAmount(totalAmount);
        setBookingStatus(bookingStatus);
    }

    // Getters
    public Integer getBookingId() {
        return bookingId;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public Integer getEventId() {
        return eventId;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    // Setters
    public void setCustomerId(Integer customerId) {
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        this.customerId = customerId;
    }

    public void setEventId(Integer eventId) {
        if (eventId == null || eventId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid event ID.");
        }

        this.eventId = eventId;
    }

    public void setBookingReference(String bookingReference) {
        validateBookingReference(bookingReference);
        this.bookingReference = bookingReference.trim();
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        validateTotalAmount(totalAmount);

        this.totalAmount = totalAmount.setScale(
                2, RoundingMode.UNNECESSARY);
    }

    public void setBookingStatus(BookingStatus bookingStatus) {
        if (bookingStatus == null) {
            throw new IllegalArgumentException(
                    "Booking status cannot be null.");
        }

        this.bookingStatus = bookingStatus;
    }

    // Validation Methods
    private void validateBookingReference(String bookingReference) {

        if (bookingReference == null || bookingReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Booking reference cannot be empty.");
        }

        if (bookingReference.trim().length() > 30) {
            throw new IllegalArgumentException(
                    "Booking reference cannot exceed 30 characters.");
        }
    }

    private void validateBookingDate(LocalDateTime bookingDate) {

        if (bookingDate == null) {
            throw new IllegalArgumentException(
                    "Booking date cannot be null.");
        }
    }

    private void validateTotalAmount(BigDecimal totalAmount) {

        if (totalAmount == null
                || totalAmount.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Total amount cannot be negative or null.");
        }

        try {
            BigDecimal normalizedAmount = totalAmount.setScale(
                    2, RoundingMode.UNNECESSARY);

            if (normalizedAmount.precision() > 10) {
                throw new IllegalArgumentException(
                        "Total amount exceeds DECIMAL(10,2) limit.");
            }

        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Total amount cannot have more than 2 decimal places.", e);
        }
    }

    // Business Methods
    public boolean isPending() {
        return bookingStatus == BookingStatus.PENDING;
    }

    public boolean isConfirmed() {
        return bookingStatus == BookingStatus.CONFIRMED;
    }

    public boolean isCancelled() {
        return bookingStatus == BookingStatus.CANCELLED;
    }

    public void confirm() {
        bookingStatus = BookingStatus.CONFIRMED;
    }

    public void cancel() {
        bookingStatus = BookingStatus.CANCELLED;
    }

    // Object Methods
    @Override
    public String toString() {
        return "Booking{" +
                "bookingId=" + bookingId +
                ", customerId=" + customerId +
                ", eventId=" + eventId +
                ", bookingReference='" + bookingReference + '\'' +
                ", bookingDate=" + bookingDate +
                ", totalAmount=" + totalAmount +
                ", bookingStatus=" + bookingStatus +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Booking)) {
            return false;
        }

        Booking booking = (Booking) obj;

        return bookingId != null
                && bookingId.equals(booking.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(bookingId);
    }
}
