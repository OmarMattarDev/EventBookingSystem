
package com.eventbooking.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class BookingItem {

    // Fields
    private Integer bookingItemId;
    private Integer bookingId;
    private Integer ticketTypeId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    // Constructor for new booking items
    public BookingItem(Integer bookingId, Integer ticketTypeId,
                       Integer quantity, BigDecimal unitPrice) {

        setBookingId(bookingId);
        setTicketTypeId(ticketTypeId);
        setQuantity(quantity);
        setUnitPrice(unitPrice);

        this.subtotal = calculateSubtotal();
    }

    // Constructor for database mapping
    public BookingItem(Integer bookingItemId, Integer bookingId,
                       Integer ticketTypeId, Integer quantity,
                       BigDecimal unitPrice, BigDecimal subtotal) {

        if (bookingItemId == null || bookingItemId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking item ID.");
        }

        this.bookingItemId = bookingItemId;

        setBookingId(bookingId);
        setTicketTypeId(ticketTypeId);
        setQuantity(quantity);
        setUnitPrice(unitPrice);

        validateSubtotal(subtotal);

        if (subtotal.compareTo(calculateSubtotal()) != 0) {
            throw new IllegalArgumentException(
                    "Subtotal does not match quantity and unit price.");
        }

        this.subtotal = subtotal.setScale(
                2, RoundingMode.UNNECESSARY);
    }

    // Getters
    public Integer getBookingItemId() {
        return bookingItemId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public Integer getTicketTypeId() {
        return ticketTypeId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    // Setters
    public void setBookingId(Integer bookingId) {
        if (bookingId == null || bookingId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking ID.");
        }

        this.bookingId = bookingId;
    }

    public void setTicketTypeId(Integer ticketTypeId) {
        if (ticketTypeId == null || ticketTypeId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid ticket type ID.");
        }

        this.ticketTypeId = ticketTypeId;
    }

    public void setQuantity(Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        this.quantity = quantity;

        if (unitPrice != null) {
            this.subtotal = calculateSubtotal();
        }
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        validateUnitPrice(unitPrice);

        this.unitPrice = unitPrice.setScale(
                2, RoundingMode.UNNECESSARY);

        if (quantity != null) {
            this.subtotal = calculateSubtotal();
        }
    }

    // Validation Methods
    private void validateUnitPrice(BigDecimal unitPrice) {

        if (unitPrice == null
                || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Unit price must be greater than zero.");
        }

        try {
            BigDecimal normalizedPrice = unitPrice.setScale(
                    2, RoundingMode.UNNECESSARY);

            if (normalizedPrice.precision() > 10) {
                throw new IllegalArgumentException(
                        "Unit price exceeds DECIMAL(10,2) limit.");
            }

        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Unit price cannot have more than 2 decimal places.", e);
        }
    }

    private void validateSubtotal(BigDecimal subtotal) {

        if (subtotal == null
                || subtotal.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Subtotal cannot be negative or null.");
        }

        try {
            BigDecimal normalizedSubtotal = subtotal.setScale(
                    2, RoundingMode.UNNECESSARY);

            if (normalizedSubtotal.precision() > 10) {
                throw new IllegalArgumentException(
                        "Subtotal exceeds DECIMAL(10,2) limit.");
            }

        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Subtotal cannot have more than 2 decimal places.", e);
        }
    }

    private BigDecimal calculateSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.UNNECESSARY);
    }

    // Business Methods
    public void updateQuantity(Integer quantity) {
        setQuantity(quantity);
    }

    // Object Methods
    @Override
    public String toString() {
        return "BookingItem{" +
                "bookingItemId=" + bookingItemId +
                ", bookingId=" + bookingId +
                ", ticketTypeId=" + ticketTypeId +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof BookingItem)) {
            return false;
        }

        BookingItem bookingItem = (BookingItem) obj;

        return bookingItemId != null
                && bookingItemId.equals(bookingItem.bookingItemId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(bookingItemId);
    }
}
