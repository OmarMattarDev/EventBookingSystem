
package com.eventbooking.dao;

import com.eventbooking.model.Customer;
import com.eventbooking.model.enums.CustomerStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    private final Connection connection;

    public CustomerDAO(Connection connection) {

        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }

        this.connection = connection;
    }

    // Add Customer

    public int addCustomer(Customer customer) throws SQLException {

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

        String sql = """
                INSERT INTO customers
                (first_name, last_name, email, phone_number, customer_status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhoneNumber());
            ps.setString(5, customer.getCustomerStatus().name());

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating customer failed");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }

                throw new SQLException("Creating customer failed, no ID obtained");
            }
        }
    }

    // Get Customer By ID

    public Customer getCustomerById(int customerId) throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Customer ID must be positive");
        }

        String sql = """
                SELECT *
                FROM customers
                WHERE customer_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet resultSet = ps.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToCustomer(resultSet);
                }

                return null;
            }
        }
    }

    // Get Customer By Email

    public Customer getCustomerByEmail(String email) throws SQLException {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }

        String sql = """
                SELECT *
                FROM customers
                WHERE email = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            try (ResultSet resultSet = ps.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToCustomer(resultSet);
                }

                return null;
            }
        }
    }

    // Get All Customers

    public List<Customer> getAllCustomers() throws SQLException {

        String sql = """
                SELECT *
                FROM customers
                """;

        List<Customer> customers = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet resultSet = ps.executeQuery()) {

            while (resultSet.next()) {
                customers.add(mapResultSetToCustomer(resultSet));
            }
        }

        return customers;
    }

    // Update Customer

    public boolean updateCustomer(Customer customer) throws SQLException {

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }

        if (customer.getCustomerId() == null ||
                customer.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Invalid customer ID");
        }

        String sql = """
                UPDATE customers
                SET first_name = ?,
                    last_name = ?,
                    email = ?,
                    phone_number = ?,
                    customer_status = ?
                WHERE customer_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhoneNumber());
            ps.setString(5, customer.getCustomerStatus().name());
            ps.setInt(6, customer.getCustomerId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete Customer

    public boolean deleteCustomer(int customerId) throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Customer ID must be positive");
        }

        String sql = """
                DELETE FROM customers
                WHERE customer_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            return ps.executeUpdate() > 0;
        }
    }

    // ResultSet Mapping

    private Customer mapResultSetToCustomer(ResultSet resultSet)
            throws SQLException {

        Integer customerId = resultSet.getInt("customer_id");

        String firstName = resultSet.getString("first_name");
        String lastName = resultSet.getString("last_name");
        String email = resultSet.getString("email");
        String phoneNumber = resultSet.getString("phone_number");

        CustomerStatus customerStatus = CustomerStatus.valueOf(
                resultSet.getString("customer_status")
        );

        Timestamp timestamp = resultSet.getTimestamp("registration_date");

        LocalDateTime registrationDate = timestamp != null
                ? timestamp.toLocalDateTime()
                : null;

        return new Customer(
                customerId,
                firstName,
                lastName,
                email,
                phoneNumber,
                customerStatus,
                registrationDate
        );
    }
}
