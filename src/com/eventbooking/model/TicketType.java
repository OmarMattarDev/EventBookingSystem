
package com.eventbooking.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class TicketType {

    // Fields
    private Integer ticketTypeId;
    private Integer eventId;
    private String ticketName;
    private BigDecimal price;
    private Integer totalQuantity;
    private Integer soldQuantity;

    // Constructor for new ticket types
    public TicketType(Integer eventId, String ticketName,
                      BigDecimal price, Integer totalQuantity) {

        setEventId(eventId);
        setTicketName(ticketName);
        setPrice(price);
        setTotalQuantity(totalQuantity);

        this.soldQuantity = 0;
    }

    // Constructor for database mapping
    public TicketType(Integer ticketTypeId, Integer eventId,
                      String ticketName, BigDecimal price,
                      Integer totalQuantity, Integer soldQuantity) {

        if (ticketTypeId == null || ticketTypeId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid ticket type ID.");
        }

        this.ticketTypeId = ticketTypeId;

        setEventId(eventId);
        setTicketName(ticketName);
        setPrice(price);
        setTotalQuantity(totalQuantity);
        setSoldQuantity(soldQuantity);
    }

    // Getters
    public Integer getTicketTypeId() {
        return ticketTypeId;
    }

    public Integer getEventId() {
        return eventId;
    }

    public String getTicketName() {
        return ticketName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public Integer getSoldQuantity() {
        return soldQuantity;
    }

    // Setters
    public void setEventId(Integer eventId) {
        if (eventId == null || eventId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid event ID.");
        }

        this.eventId = eventId;
    }

    public void setTicketName(String ticketName) {
        validateTicketName(ticketName);
        this.ticketName = ticketName.trim();
    }

    public void setPrice(BigDecimal price) {
        validatePrice(price);

        this.price = price.setScale(
                2, RoundingMode.UNNECESSARY);
    }

    public void setTotalQuantity(Integer totalQuantity) {

        if (totalQuantity == null || totalQuantity <= 0) {
            throw new IllegalArgumentException(
                    "Total quantity must be greater than zero.");
        }

        if (soldQuantity != null && totalQuantity < soldQuantity) {
            throw new IllegalArgumentException(
                    "Total quantity cannot be less than sold quantity.");
        }

        this.totalQuantity = totalQuantity;
    }

    public void setSoldQuantity(Integer soldQuantity) {

        if (soldQuantity == null || soldQuantity < 0) {
            throw new IllegalArgumentException(
                    "Sold quantity cannot be negative.");
        }

        if (totalQuantity == null || soldQuantity > totalQuantity) {
            throw new IllegalArgumentException(
                    "Sold quantity cannot exceed total quantity.");
        }

        this.soldQuantity = soldQuantity;
    }

    // Validation Methods
    private void validateTicketName(String ticketName) {

        if (ticketName == null || ticketName.isBlank()) {
            throw new IllegalArgumentException(
                    "Ticket name cannot be empty.");
        }

        if (ticketName.trim().length() > 50) {
            throw new IllegalArgumentException(
                    "Ticket name cannot exceed 50 characters.");
        }
    }

    private void validatePrice(BigDecimal price) {

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Price must be greater than zero.");
        }

        try {
            BigDecimal normalizedPrice = price.setScale(
                    2, RoundingMode.UNNECESSARY);

            if (normalizedPrice.precision() > 10) {
                throw new IllegalArgumentException(
                        "Price exceeds DECIMAL(10,2) limit.");
            }

        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Price cannot have more than 2 decimal places.", e);
        }
    }

    // Business Methods
    public Integer getAvailableQuantity() {
        return totalQuantity - soldQuantity;
    }

    public boolean isSoldOut() {
        return getAvailableQuantity() == 0;
    }

    public void sellTickets(Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        if (quantity > getAvailableQuantity()) {
            throw new IllegalArgumentException(
                    "Not enough tickets available.");
        }

        soldQuantity += quantity;
    }

    // Object Methods
    @Override
    public String toString() {
        return "TicketType{" +
                "ticketTypeId=" + ticketTypeId +
                ", eventId=" + eventId +
                ", ticketName='" + ticketName + '\'' +
                ", price=" + price +
                ", totalQuantity=" + totalQuantity +
                ", soldQuantity=" + soldQuantity +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof TicketType)) {
            return false;
        }

        TicketType ticketType = (TicketType) obj;

        return ticketTypeId != null
                && ticketTypeId.equals(ticketType.ticketTypeId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(ticketTypeId);
    }
}
