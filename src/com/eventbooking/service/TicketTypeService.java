
package com.eventbooking.service;

import com.eventbooking.dao.TicketTypeDAO;
import com.eventbooking.model.TicketType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.IntSummaryStatistics;

public class TicketTypeService {

    private final TicketTypeDAO ticketTypeDAO;

    public TicketTypeService(Connection connection) {
        this.ticketTypeDAO = new TicketTypeDAO(connection);
    }

    // ==================== CRUD OPERATIONS ====================

    // Add Ticket Type
    public int addTicketType(TicketType ticketType) throws SQLException {

        validateTicketType(ticketType);

        List<TicketType> eventTicketTypes =
                ticketTypeDAO.getTicketTypesByEventId(
                        ticketType.getEventId());

        boolean nameExists = eventTicketTypes.stream()
                .anyMatch(existing ->
                        existing.getTicketName()
                                .equalsIgnoreCase(ticketType.getTicketName()));

        if (nameExists) {
            throw new IllegalStateException(
                    "Ticket name already exists for this event.");
        }

        return ticketTypeDAO.addTicketType(ticketType);
    }

    // Get Ticket Type By ID
    public TicketType getTicketTypeById(int ticketTypeId)
            throws SQLException {

        if (ticketTypeId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid ticket type ID.");
        }

        return ticketTypeDAO.getTicketTypeById(ticketTypeId);
    }

    // Get All Ticket Types
    public List<TicketType> getAllTicketTypes() throws SQLException {
        return ticketTypeDAO.getAllTicketTypes();
    }

    // Get Ticket Types By Event ID
    public List<TicketType> getTicketTypesByEventId(int eventId)
            throws SQLException {

        if (eventId <= 0) {
            throw new IllegalArgumentException("Invalid event ID.");
        }

        return ticketTypeDAO.getTicketTypesByEventId(eventId);
    }

    // Update Ticket Type
    public boolean updateTicketType(TicketType ticketType)
            throws SQLException {

        validateTicketType(ticketType);

        if (ticketType.getTicketTypeId() == null ||
                ticketType.getTicketTypeId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid ticket type ID.");
        }

        TicketType existingTicketType =
                getTicketTypeById(ticketType.getTicketTypeId());

        if (existingTicketType == null) {
            return false;
        }

        List<TicketType> eventTicketTypes =
                ticketTypeDAO.getTicketTypesByEventId(
                        ticketType.getEventId());

        boolean nameExists = eventTicketTypes.stream()
                .anyMatch(existing ->
                        !existing.getTicketTypeId()
                                .equals(ticketType.getTicketTypeId())
                                &&
                                existing.getTicketName()
                                        .equalsIgnoreCase(ticketType.getTicketName()));

        if (nameExists) {
            throw new IllegalStateException(
                    "Ticket name already exists for this event.");
        }

        return ticketTypeDAO.updateTicketType(ticketType);
    }

    // Delete Ticket Type
    public boolean deleteTicketType(int ticketTypeId)
            throws SQLException {

        if (ticketTypeId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid ticket type ID.");
        }

        return ticketTypeDAO.deleteTicketType(ticketTypeId);
    }

    // ==================== BUSINESS OPERATIONS ====================

    // Get Available Ticket Quantity
    public int getAvailableQuantity(int ticketTypeId)
            throws SQLException {

        TicketType ticketType = getTicketTypeById(ticketTypeId);

        if (ticketType == null) {
            return 0;
        }

        return ticketType.getAvailableQuantity();
    }

    // Check Whether Ticket Type Is Sold Out
    public boolean isSoldOut(int ticketTypeId) throws SQLException {

        TicketType ticketType = getTicketTypeById(ticketTypeId);

        return ticketType == null || ticketType.isSoldOut();
    }

    // Check Ticket Availability
    public boolean hasAvailableTickets(int ticketTypeId, int quantity)
            throws SQLException {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive.");
        }

        TicketType ticketType = getTicketTypeById(ticketTypeId);

        return ticketType != null &&
                ticketType.getAvailableQuantity() >= quantity;
    }

    // Validate Ticket Type Data
    private void validateTicketType(TicketType ticketType) {

        if (ticketType == null) {
            throw new IllegalArgumentException(
                    "Ticket type cannot be null.");
        }

        if (ticketType.getEventId() == null ||
                ticketType.getEventId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid event ID.");
        }

        if (ticketType.getTicketName() == null ||
                ticketType.getTicketName().isBlank()) {
            throw new IllegalArgumentException(
                    "Ticket name cannot be blank.");
        }

        if (ticketType.getPrice() == null ||
                ticketType.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Ticket price must be greater than zero.");
        }

        if (ticketType.getTotalQuantity() == null ||
                ticketType.getTotalQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Total quantity must be positive.");
        }

        if (ticketType.getSoldQuantity() == null ||
                ticketType.getSoldQuantity() < 0 ||
                ticketType.getSoldQuantity() >
                        ticketType.getTotalQuantity()) {
            throw new IllegalArgumentException(
                    "Invalid sold quantity.");
        }
    }

    // ==================== STREAM API OPERATIONS ====================

    // Search Ticket Types By Name
    public List<TicketType> searchTicketTypesByName(String name)
            throws SQLException {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Ticket name cannot be blank.");
        }

        String keyword = name.trim().toLowerCase(Locale.ROOT);

        return getAllTicketTypes()
                .stream()
                .filter(ticket ->
                        ticket.getTicketName()
                                .toLowerCase(Locale.ROOT)
                                .contains(keyword))
                .toList();
    }

    // Get Available Ticket Types
    public List<TicketType> getAvailableTicketTypes()
            throws SQLException {

        return getAllTicketTypes()
                .stream()
                .filter(ticket -> !ticket.isSoldOut())
                .toList();
    }

    // Get Sold Out Ticket Types
    public List<TicketType> getSoldOutTicketTypes()
            throws SQLException {

        return getAllTicketTypes()
                .stream()
                .filter(TicketType::isSoldOut)
                .toList();
    }

    // Get Ticket Types Sorted By Price
    public List<TicketType> getTicketTypesSortedByPrice()
            throws SQLException {

        return getAllTicketTypes()
                .stream()
                .sorted(Comparator.comparing(TicketType::getPrice))
                .toList();
    }

    // Get Ticket Types Sorted By Available Quantity
    public List<TicketType> getTicketTypesSortedByAvailability()
            throws SQLException {

        return getAllTicketTypes()
                .stream()
                .sorted(
                        Comparator.comparingInt(
                                TicketType::getAvailableQuantity
                        ).reversed()
                )
                .toList();
    }

    // Get Ticket Names
    public List<String> getTicketNames() throws SQLException {

        return getAllTicketTypes()
                .stream()
                .map(TicketType::getTicketName)
                .toList();
    }

    // Group Ticket Types By Event ID
    public Map<Integer, List<TicketType>> groupTicketTypesByEvent()
            throws SQLException {

        return getAllTicketTypes()
                .stream()
                .collect(
                        Collectors.groupingBy(TicketType::getEventId)
                );
    }

    // Get Ticket Type Count By Event
    public Map<Integer, Long> getTicketTypeCountByEvent()
            throws SQLException {

        return getAllTicketTypes()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                TicketType::getEventId,
                                Collectors.counting()
                        )
                );
    }

    // ==================== STATISTICS ====================

    // Get Total Ticket Types Count
    public int getTicketTypeCount() throws SQLException {
        return getAllTicketTypes().size();
    }

    // Get Total Tickets Quantity
    public int getTotalTicketQuantity() throws SQLException {

        return getAllTicketTypes()
                .stream()
                .mapToInt(TicketType::getTotalQuantity)
                .sum();
    }

    // Get Total Sold Tickets
    public int getTotalSoldTickets() throws SQLException {

        return getAllTicketTypes()
                .stream()
                .mapToInt(TicketType::getSoldQuantity)
                .sum();
    }

    // Get Total Available Tickets
    public int getTotalAvailableTickets() throws SQLException {

        return getAllTicketTypes()
                .stream()
                .mapToInt(TicketType::getAvailableQuantity)
                .sum();
    }

    // Get Average Ticket Price
    public BigDecimal getAverageTicketPrice() throws SQLException {

        List<TicketType> ticketTypes = getAllTicketTypes();

        if (ticketTypes.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalPrice = ticketTypes.stream()
                .map(TicketType::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalPrice.divide(
                BigDecimal.valueOf(ticketTypes.size()),
                2,
                RoundingMode.HALF_UP
        );
    }

    // Get Available Quantity Statistics
    public IntSummaryStatistics getAvailabilityStatistics()
            throws SQLException {

        return getAllTicketTypes()
                .stream()
                .mapToInt(TicketType::getAvailableQuantity)
                .summaryStatistics();
    }
}
