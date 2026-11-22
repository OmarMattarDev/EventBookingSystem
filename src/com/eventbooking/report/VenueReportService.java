
package com.eventbooking.report;

import com.eventbooking.dao.EventDAO;
import com.eventbooking.dao.VenueDAO;

import com.eventbooking.model.Event;
import com.eventbooking.model.Venue;

import com.eventbooking.model.enums.VenueStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class VenueReportService {

    private final VenueDAO venueDAO;
    private final EventDAO eventDAO;

    public VenueReportService(Connection connection) {

        Objects.requireNonNull(
                connection,
                "Database connection cannot be null."
        );

        this.venueDAO = new VenueDAO(connection);
        this.eventDAO = new EventDAO(connection);
    }

    // Get Total Number Of Venues
    public int getTotalVenues() throws SQLException {

        List<Venue> venues = venueDAO.getAllVenues();

        return venues.size();
    }

    // Get Number Of Venues By Status
    public int getVenueCountByStatus(
            VenueStatus status) throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Venue status cannot be null."
            );
        }

        List<Venue> venues = venueDAO.getAllVenues();

        int count = 0;

        for (Venue venue : venues) {

            if (venue.getVenueStatus() == status) {
                count++;
            }
        }

        return count;
    }

    // Get Total Capacity Of All Venues
    public int getTotalVenueCapacity() throws SQLException {

        List<Venue> venues = venueDAO.getAllVenues();

        int totalCapacity = 0;

        for (Venue venue : venues) {

            totalCapacity += venue.getCapacity();
        }

        return totalCapacity;
    }

    // Get Number Of Events At A Specific Venue
    public int getEventCountAtVenue(
            int venueId) throws SQLException {

        validateVenueId(venueId);

        Venue venue = venueDAO.getVenueById(venueId);

        if (venue == null) {
            throw new IllegalArgumentException(
                    "Venue does not exist."
            );
        }

        List<Event> events =
                eventDAO.getEventsByVenueId(venueId);

        return events.size();
    }

    // Get Events At A Specific Venue
    public List<Event> getEventsAtVenue(
            int venueId) throws SQLException {

        validateVenueId(venueId);

        Venue venue = venueDAO.getVenueById(venueId);

        if (venue == null) {
            throw new IllegalArgumentException(
                    "Venue does not exist."
            );
        }

        return eventDAO.getEventsByVenueId(venueId);
    }

    // Validate Venue ID
    private void validateVenueId(int venueId) {

        if (venueId <= 0) {
            throw new IllegalArgumentException(
                    "Venue ID must be positive."
            );
        }
    }
}
