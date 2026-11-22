
package com.eventbooking.service;

import com.eventbooking.dao.VenueDAO;
import com.eventbooking.model.Venue;
import com.eventbooking.model.enums.VenueStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.IntSummaryStatistics;

public class VenueService {

    private final VenueDAO venueDAO;

    public VenueService(Connection connection) {
        this.venueDAO = new VenueDAO(connection);
    }

    // ==================== CRUD OPERATIONS ====================

    // Add Venue
    public int addVenue(Venue venue) throws SQLException {

        if (venue == null) {
            throw new IllegalArgumentException("Venue cannot be null.");
        }

        return venueDAO.addVenue(venue);
    }

    // Get Venue By ID
    public Venue getVenueById(int venueId) throws SQLException {

        if (venueId <= 0) {
            throw new IllegalArgumentException("Invalid venue ID.");
        }

        return venueDAO.getVenueById(venueId);
    }

    // Get All Venues
    public List<Venue> getAllVenues() throws SQLException {
        return venueDAO.getAllVenues();
    }

    // Get Venues By City
    public List<Venue> getVenuesByCity(String city) throws SQLException {

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City cannot be blank.");
        }

        return venueDAO.getVenuesByCity(city.trim());
    }

    // Update Venue
    public boolean updateVenue(Venue venue) throws SQLException {

        if (venue == null || venue.getVenueId() == null
                || venue.getVenueId() <= 0) {
            throw new IllegalArgumentException("Invalid venue.");
        }

        return venueDAO.updateVenue(venue);
    }

    // Delete Venue
    public boolean deleteVenue(int venueId) throws SQLException {

        if (venueId <= 0) {
            throw new IllegalArgumentException("Invalid venue ID.");
        }

        return venueDAO.deleteVenue(venueId);
    }

    // ==================== BUSINESS OPERATIONS ====================

    // Activate Venue
    public boolean activateVenue(int venueId) throws SQLException {

        Venue venue = getVenueById(venueId);

        if (venue == null) {
            return false;
        }

        if (venue.getVenueStatus() == VenueStatus.ACTIVE) {
            return false;
        }

        venue.activate();

        return venueDAO.updateVenue(venue);
    }

    // Deactivate Venue
    public boolean deactivateVenue(int venueId) throws SQLException {

        Venue venue = getVenueById(venueId);

        if (venue == null) {
            return false;
        }

        if (venue.getVenueStatus() == VenueStatus.INACTIVE) {
            return false;
        }

        venue.deactivate();

        return venueDAO.updateVenue(venue);
    }

    // Check Whether Venue Can Accommodate Required Capacity
    public boolean canAccommodate(int venueId, int requiredCapacity)
            throws SQLException {

        if (requiredCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Required capacity must be positive.");
        }

        Venue venue = getVenueById(venueId);

        if (venue == null || !venue.isActive()) {
            return false;
        }

        return venue.canAccommodate(requiredCapacity);
    }

    // ==================== STREAM API OPERATIONS ====================

    // Get Venues By Status
    public List<Venue> getVenuesByStatus(VenueStatus status)
            throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }

        return getAllVenues()
                .stream()
                .filter(venue -> venue.getVenueStatus() == status)
                .toList();
    }

    // Get Venues That Can Accommodate Required Capacity
    public List<Venue> getVenuesByMinimumCapacity(int requiredCapacity)
            throws SQLException {

        if (requiredCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Required capacity must be positive.");
        }

        return getAllVenues()
                .stream()
                .filter(Venue::isActive)
                .filter(venue -> venue.canAccommodate(requiredCapacity))
                .toList();
    }

    // Search Venues By Name
    public List<Venue> searchVenuesByName(String name)
            throws SQLException {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }

        String keyword = name.trim().toLowerCase(Locale.ROOT);

        return getAllVenues()
                .stream()
                .filter(venue ->
                        venue.getVenueName()
                                .toLowerCase(Locale.ROOT)
                                .contains(keyword))
                .toList();
    }

    // Get Venues Sorted By Name
    public List<Venue> getVenuesSortedByName() throws SQLException {

        return getAllVenues()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Venue::getVenueName,
                                String.CASE_INSENSITIVE_ORDER
                        )
                )
                .toList();
    }

    // Get Venues Sorted By Capacity
    public List<Venue> getVenuesSortedByCapacity() throws SQLException {

        return getAllVenues()
                .stream()
                .sorted(
                        Comparator.comparingInt(Venue::getCapacity)
                                .reversed()
                )
                .toList();
    }

    // Group Venues By City
    public Map<String, List<Venue>> groupVenuesByCity()
            throws SQLException {

        return getAllVenues()
                .stream()
                .collect(
                        Collectors.groupingBy(Venue::getCity)
                );
    }

    // Get Venue Count By Status
    public Map<VenueStatus, Long> getVenueCountByStatus()
            throws SQLException {

        return getAllVenues()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Venue::getVenueStatus,
                                Collectors.counting()
                        )
                );
    }

    // ==================== STATISTICS ====================

    // Get Total Venues Count
    public int getVenueCount() throws SQLException {
        return getAllVenues().size();
    }

    // Get Active Venues Count
    public long getActiveVenueCount() throws SQLException {

        return getAllVenues()
                .stream()
                .filter(Venue::isActive)
                .count();
    }

    // Get Inactive Venues Count
    public long getInactiveVenueCount() throws SQLException {

        return getAllVenues()
                .stream()
                .filter(venue -> !venue.isActive())
                .count();
    }

    // Get Total Capacity Of All Venues
    public int getTotalCapacity() throws SQLException {

        return getAllVenues()
                .stream()
                .mapToInt(Venue::getCapacity)
                .sum();
    }

    // Get Capacity Statistics
    public IntSummaryStatistics getCapacityStatistics()
            throws SQLException {

        return getAllVenues()
                .stream()
                .mapToInt(Venue::getCapacity)
                .summaryStatistics();
    }
}
