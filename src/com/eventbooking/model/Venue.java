
package com.eventbooking.model;

import com.eventbooking.model.enums.VenueStatus;

import java.util.Objects;

public class Venue {

    // Fields
    private Integer venueId;
    private String venueName;
    private String address;
    private String city;
    private Integer capacity;
    private VenueStatus venueStatus;

    // Constructor for new venues
    public Venue(String venueName, String address,
                 String city, Integer capacity) {

        setVenueName(venueName);
        setAddress(address);
        setCity(city);
        setCapacity(capacity);

        this.venueStatus = VenueStatus.ACTIVE;
    }

    // Constructor for database mapping
    public Venue(Integer venueId, String venueName,
                 String address, String city,
                 Integer capacity, VenueStatus venueStatus) {

        if (venueId == null || venueId <= 0) {
            throw new IllegalArgumentException("Invalid venue ID.");
        }

        this.venueId = venueId;

        setVenueName(venueName);
        setAddress(address);
        setCity(city);
        setCapacity(capacity);
        setVenueStatus(venueStatus);
    }

    // Getters
    public Integer getVenueId() {
        return venueId;
    }

    public String getVenueName() {
        return venueName;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public VenueStatus getVenueStatus() {
        return venueStatus;
    }

    // Setters
    public void setVenueName(String venueName) {
        validateText(venueName, "Venue name", 100);
        this.venueName = venueName.trim();
    }

    public void setAddress(String address) {
        validateText(address, "Address", 255);
        this.address = address.trim();
    }

    public void setCity(String city) {
        validateText(city, "City", 100);
        this.city = city.trim();
    }

    public void setCapacity(Integer capacity) {
        if (capacity == null || capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero.");
        }

        this.capacity = capacity;
    }

    public void setVenueStatus(VenueStatus venueStatus) {
        if (venueStatus == null) {
            throw new IllegalArgumentException(
                    "Venue status cannot be null.");
        }

        this.venueStatus = venueStatus;
    }

    // Validation Methods
    private void validateText(String value, String fieldName,
                              int maxLength) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty.");
        }

        if (value.trim().length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " cannot exceed "
                            + maxLength + " characters.");
        }
    }

    // Business Methods
    public boolean isActive() {
        return venueStatus == VenueStatus.ACTIVE;
    }

    public void activate() {
        venueStatus = VenueStatus.ACTIVE;
    }

    public void deactivate() {
        venueStatus = VenueStatus.INACTIVE;
    }

    public boolean canAccommodate(Integer attendees) {
        if (attendees == null || attendees <= 0) {
            throw new IllegalArgumentException(
                    "Attendees must be greater than zero.");
        }

        return attendees <= capacity;
    }

    // Object Methods
    @Override
    public String toString() {
        return "Venue{" +
                "venueId=" + venueId +
                ", venueName='" + venueName + '\'' +
                ", address='" + address + '\'' +
                ", city='" + city + '\'' +
                ", capacity=" + capacity +
                ", venueStatus=" + venueStatus +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Venue)) {
            return false;
        }

        Venue venue = (Venue) obj;

        return venueId != null
                && venueId.equals(venue.venueId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(venueId);
    }
}
