
package com.eventbooking.report;

import com.eventbooking.dao.BookingDAO;
import com.eventbooking.dao.PaymentDAO;
import com.eventbooking.dao.TicketTypeDAO;

import com.eventbooking.model.Booking;
import com.eventbooking.model.Payment;
import com.eventbooking.model.TicketType;

import com.eventbooking.model.enums.BookingStatus;
import com.eventbooking.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class BookingReportService {

    private final BookingDAO bookingDAO;
    private final PaymentDAO paymentDAO;
    private final TicketTypeDAO ticketTypeDAO;

    public BookingReportService(Connection connection) {

        Objects.requireNonNull(
                connection,
                "Database connection cannot be null."
        );

        this.bookingDAO = new BookingDAO(connection);
        this.paymentDAO = new PaymentDAO(connection);
        this.ticketTypeDAO = new TicketTypeDAO(connection);
    }

    // Get Total Number Of Bookings
    public int getTotalBookings() throws SQLException {

        List<Booking> bookings = bookingDAO.getAllBookings();

        return bookings.size();
    }

    // Get Booking Count By Status
    public int getBookingCountByStatus(
            BookingStatus status) throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Booking status cannot be null."
            );
        }

        List<Booking> bookings =
                bookingDAO.getBookingsByStatus(status);

        return bookings.size();
    }

    // Get Total Revenue From Paid Payments
    public BigDecimal getTotalRevenue() throws SQLException {

        List<Payment> payments = paymentDAO.getAllPayments();

        BigDecimal totalRevenue = BigDecimal.ZERO;

        for (Payment payment : payments) {

            if (payment.isPaid()) {
                totalRevenue = totalRevenue.add(
                        payment.getAmount()
                );
            }
        }

        return totalRevenue;
    }

    // Get Revenue By Payment Method
    public BigDecimal getRevenueByPaymentMethod(
            PaymentMethod method) throws SQLException {

        if (method == null) {
            throw new IllegalArgumentException(
                    "Payment method cannot be null."
            );
        }

        List<Payment> payments =
                paymentDAO.getPaymentsByMethod(method);

        BigDecimal revenue = BigDecimal.ZERO;

        for (Payment payment : payments) {

            if (payment.isPaid()) {
                revenue = revenue.add(
                        payment.getAmount()
                );
            }
        }

        return revenue;
    }

    // Get Total Number Of Sold Tickets
    public int getTotalTicketsSold() throws SQLException {

        List<TicketType> ticketTypes =
                ticketTypeDAO.getAllTicketTypes();

        int totalSold = 0;

        for (TicketType ticketType : ticketTypes) {

            totalSold += ticketType.getSoldQuantity();
        }

        return totalSold;
    }

    // Get Total Number Of Available Tickets
    public int getTotalAvailableTickets() throws SQLException {

        List<TicketType> ticketTypes =
                ticketTypeDAO.getAllTicketTypes();

        int totalAvailable = 0;

        for (TicketType ticketType : ticketTypes) {

            totalAvailable += ticketType.getAvailableQuantity();
        }

        return totalAvailable;
    }
}
