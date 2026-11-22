
package com.eventbooking.dao;

import com.eventbooking.model.TicketType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TicketTypeDAO {

    private final Connection connection;

    public TicketTypeDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }

        this.connection = connection;
    }

    // Add Ticket Type

    public int addTicketType(TicketType ticketType) throws SQLException {

        if (ticketType == null) {
            throw new IllegalArgumentException("Ticket type cannot be null");
        }

        String sql = """
                INSERT INTO ticket_types
                (event_id, ticket_name, price, total_quantity)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, ticketType.getEventId());
            ps.setString(2, ticketType.getTicketName());
            ps.setBigDecimal(3, ticketType.getPrice());
            ps.setInt(4, ticketType.getTotalQuantity());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating ticket type failed");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }

                throw new SQLException(
                        "Creating ticket type failed, no ID obtained"
                );
            }
        }
    }

    // Get Ticket Type By ID

    public TicketType getTicketTypeById(int ticketTypeId)
            throws SQLException {

        if (ticketTypeId <= 0) {
            throw new IllegalArgumentException(
                    "Ticket type ID must be positive"
            );
        }

        String sql = """
                SELECT *
                FROM ticket_types
                WHERE ticket_type_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, ticketTypeId);

            try (ResultSet resultSet = ps.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToTicketType(resultSet);
                }

                return null;
            }
        }
    }

    // Get All Ticket Types

    public List<TicketType> getAllTicketTypes() throws SQLException {

        String sql = """
                SELECT *
                FROM ticket_types
                """;

        List<TicketType> ticketTypes = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                ticketTypes.add(mapResultSetToTicketType(resultSet));
            }
        }

        return ticketTypes;
    }

    // Get Ticket Types By Event ID

    public List<TicketType> getTicketTypesByEventId(int eventId)
            throws SQLException {

        if (eventId <= 0) {
            throw new IllegalArgumentException("Event ID must be positive");
        }

        String sql = """
                SELECT *
                FROM ticket_types
                WHERE event_id = ?
                """;

        List<TicketType> ticketTypes = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, eventId);

            try (ResultSet resultSet = ps.executeQuery()) {

                while (resultSet.next()) {
                    ticketTypes.add(mapResultSetToTicketType(resultSet));
                }
            }
        }

        return ticketTypes;
    }

    // Update Ticket Type

    public boolean updateTicketType(TicketType ticketType)
            throws SQLException {

        if (ticketType == null) {
            throw new IllegalArgumentException(
                    "Ticket type cannot be null"
            );
        }

        if (ticketType.getTicketTypeId() == null ||
                ticketType.getTicketTypeId() <= 0) {
            throw new IllegalArgumentException("Invalid ticket type ID");
        }

        String sql = """
                UPDATE ticket_types
                SET event_id = ?,
                    ticket_name = ?,
                    price = ?,
                    total_quantity = ?,
                    sold_quantity = ?
                WHERE ticket_type_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, ticketType.getEventId());
            ps.setString(2, ticketType.getTicketName());
            ps.setBigDecimal(3, ticketType.getPrice());
            ps.setInt(4, ticketType.getTotalQuantity());
            ps.setInt(5, ticketType.getSoldQuantity());
            ps.setInt(6, ticketType.getTicketTypeId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete Ticket Type

    public boolean deleteTicketType(int ticketTypeId) throws SQLException {

        if (ticketTypeId <= 0) {
            throw new IllegalArgumentException(
                    "Ticket type ID must be positive"
            );
        }

        String sql = """
                DELETE FROM ticket_types
                WHERE ticket_type_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, ticketTypeId);

            return ps.executeUpdate() > 0;
        }
    }

    // ResultSet Mapping

    private TicketType mapResultSetToTicketType(ResultSet resultSet)
            throws SQLException {

        Integer ticketTypeId = resultSet.getInt("ticket_type_id");
        Integer eventId = resultSet.getInt("event_id");

        String ticketName = resultSet.getString("ticket_name");

        BigDecimal price = resultSet.getBigDecimal("price");

        Integer totalQuantity = resultSet.getInt("total_quantity");
        Integer soldQuantity = resultSet.getInt("sold_quantity");

        return new TicketType(
                ticketTypeId,
                eventId,
                ticketName,
                price,
                totalQuantity,
                soldQuantity
        );
    }
}
