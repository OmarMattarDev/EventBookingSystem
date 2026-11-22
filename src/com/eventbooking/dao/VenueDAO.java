
package com.eventbooking.dao;

import com.eventbooking.model.Venue;
import com.eventbooking.model.enums.VenueStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VenueDAO {

    private final Connection connection;

    public VenueDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }

        this.connection = connection;
    }

    // Add Venue

    public int addVenue(Venue venue) throws SQLException {

        if (venue == null) {
            throw new IllegalArgumentException("Venue cannot be null");
        }

        String sql = """
                INSERT INTO venues
                (venue_name, address, city, capacity, venue_status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, venue.getVenueName());
            ps.setString(2, venue.getAddress());
            ps.setString(3, venue.getCity());
            ps.setInt(4, venue.getCapacity());
            ps.setString(5, venue.getVenueStatus().name());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating venue failed");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }

                throw new SQLException(
                        "Creating venue failed, no ID obtained"
                );
            }
        }
    }

    // Get Venue By ID

    public Venue getVenueById(int venueId) throws SQLException {

        if (venueId <= 0) {
            throw new IllegalArgumentException("Venue ID must be positive");
        }

        String sql = """
                SELECT *
                FROM venues
                WHERE venue_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, venueId);

            try (ResultSet resultSet = ps.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToVenue(resultSet);
                }

                return null;
            }
        }
    }

    // Get All Venues

    public List<Venue> getAllVenues() throws SQLException {

        String sql = """
                SELECT *
                FROM venues
                """;

        List<Venue> venues = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                venues.add(mapResultSetToVenue(resultSet));
            }
        }

        return venues;
    }

    // Get Venues By City

    public List<Venue> getVenuesByCity(String city) throws SQLException {

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("City cannot be null or empty");
        }

        String sql = """
                SELECT *
                FROM venues
                WHERE city = ?
                """;

        List<Venue> venues = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, city.trim());

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    venues.add(mapResultSetToVenue(resultSet));
                }
            }
        }

        return venues;
    }

    // Update Venue

    public boolean updateVenue(Venue venue) throws SQLException {

        if (venue == null) {
            throw new IllegalArgumentException("Venue cannot be null");
        }

        if (venue.getVenueId() == null || venue.getVenueId() <= 0) {
            throw new IllegalArgumentException("Invalid venue ID");
        }

        String sql = """
                UPDATE venues
                SET venue_name = ?,
                    address = ?,
                    city = ?,
                    capacity = ?,
                    venue_status = ?
                WHERE venue_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, venue.getVenueName());
            ps.setString(2, venue.getAddress());
            ps.setString(3, venue.getCity());
            ps.setInt(4, venue.getCapacity());
            ps.setString(5, venue.getVenueStatus().name());
            ps.setInt(6, venue.getVenueId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete Venue

    public boolean deleteVenue(int venueId) throws SQLException {

        if (venueId <= 0) {
            throw new IllegalArgumentException("Venue ID must be positive");
        }

        String sql = """
                DELETE FROM venues
                WHERE venue_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, venueId);

            return ps.executeUpdate() > 0;
        }
    }

    // ResultSet Mapping

    private Venue mapResultSetToVenue(ResultSet resultSet)
            throws SQLException {

        Integer venueId = resultSet.getInt("venue_id");

        String venueName = resultSet.getString("venue_name");
        String address = resultSet.getString("address");
        String city = resultSet.getString("city");

        Integer capacity = resultSet.getInt("capacity");

        VenueStatus venueStatus = VenueStatus.valueOf(
                resultSet.getString("venue_status")
        );

        return new Venue(
                venueId,
                venueName,
                address,
                city,
                capacity,
                venueStatus
        );
    }
}
