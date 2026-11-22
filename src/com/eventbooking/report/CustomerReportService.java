
package com.eventbooking.report;

import com.eventbooking.dao.BookingDAO;
import com.eventbooking.dao.CustomerDAO;

import com.eventbooking.model.Booking;
import com.eventbooking.model.Customer;

import com.eventbooking.model.enums.CustomerStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class CustomerReportService {

    private final CustomerDAO customerDAO;
    private final BookingDAO bookingDAO;

    public CustomerReportService(Connection connection) {

        Objects.requireNonNull(
                connection,
                "Database connection cannot be null."
        );

        this.customerDAO = new CustomerDAO(connection);
        this.bookingDAO = new BookingDAO(connection);
    }

    // Get Total Number Of Customers
    public int getTotalCustomers() throws SQLException {

        List<Customer> customers =
                customerDAO.getAllCustomers();

        return customers.size();
    }

    // Get Number Of Customers By Status
    public int getCustomerCountByStatus(
            CustomerStatus status) throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Customer status cannot be null."
            );
        }

        List<Customer> customers =
                customerDAO.getAllCustomers();

        int count = 0;

        for (Customer customer : customers) {

            if (customer.getCustomerStatus() == status) {
                count++;
            }
        }

        return count;
    }

    // Get Total Bookings For A Specific Customer
    public int getCustomerBookingCount(
            int customerId) throws SQLException {

        validateCustomerId(customerId);

        Customer customer =
                customerDAO.getCustomerById(customerId);

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer does not exist."
            );
        }

        List<Booking> bookings =
                bookingDAO.getBookingsByCustomerId(customerId);

        return bookings.size();
    }

    // Get Customer Booking History
    public List<Booking> getCustomerBookingHistory(
            int customerId) throws SQLException {

        validateCustomerId(customerId);

        Customer customer =
                customerDAO.getCustomerById(customerId);

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer does not exist."
            );
        }

        return bookingDAO.getBookingsByCustomerId(customerId);
    }

    // Validate Customer ID
    private void validateCustomerId(int customerId) {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive."
            );
        }
    }
}
