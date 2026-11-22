
package com.eventbooking.report;

import com.eventbooking.dao.EventDAO;
import com.eventbooking.dao.TicketTypeDAO;

import com.eventbooking.model.Event;
import com.eventbooking.model.TicketType;

import com.eventbooking.model.enums.EventStatus;
import com.eventbooking.model.enums.EventType;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class EventReportService {

    private final EventDAO eventDAO;
    private final TicketTypeDAO ticketTypeDAO;

    public EventReportService(Connection connection) {

        Objects.requireNonNull(
                connection,
                "Database connection cannot be null."
        );

        this.eventDAO = new EventDAO(connection);
        this.ticketTypeDAO = new TicketTypeDAO(connection);
    }

    // Get Total Number Of Events
    public int getTotalEvents() throws SQLException {

        List<Event> events = eventDAO.getAllEvents();

        return events.size();
    }

    // Get Number Of Events By Status
    public int getEventCountByStatus(
            EventStatus status) throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Event status cannot be null."
            );
        }

        List<Event> events =
                eventDAO.getEventsByStatus(status);

        return events.size();
    }

    // Get Number Of Events By Type
    public int getEventCountByType(
            EventType type) throws SQLException {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Event type cannot be null."
            );
        }

        List<Event> events = eventDAO.getAllEvents();

        int count = 0;

        for (Event event : events) {

            if (event.getEventType() == type) {
                count++;
            }
        }

        return count;
    }

    // Get Total Ticket Quantity For A Specific Event
    public int getTotalTicketsForEvent(
            int eventId) throws SQLException {

        validateEventId(eventId);

        List<TicketType> ticketTypes =
                ticketTypeDAO.getTicketTypesByEventId(eventId);

        int totalTickets = 0;

        for (TicketType ticketType : ticketTypes) {

            totalTickets += ticketType.getTotalQuantity();
        }

        return totalTickets;
    }

    // Get Sold Tickets For A Specific Event
    public int getSoldTicketsForEvent(
            int eventId) throws SQLException {

        validateEventId(eventId);

        List<TicketType> ticketTypes =
                ticketTypeDAO.getTicketTypesByEventId(eventId);

        int soldTickets = 0;

        for (TicketType ticketType : ticketTypes) {

            soldTickets += ticketType.getSoldQuantity();
        }

        return soldTickets;
    }

    // Get Available Tickets For A Specific Event
    public int getAvailableTicketsForEvent(
            int eventId) throws SQLException {

        validateEventId(eventId);

        List<TicketType> ticketTypes =
                ticketTypeDAO.getTicketTypesByEventId(eventId);

        int availableTickets = 0;

        for (TicketType ticketType : ticketTypes) {

            availableTickets += ticketType.getAvailableQuantity();
        }

        return availableTickets;
    }

    // Validate Event ID
    private void validateEventId(int eventId) {

        if (eventId <= 0) {
            throw new IllegalArgumentException(
                    "Event ID must be positive."
            );
        }
    }
}
