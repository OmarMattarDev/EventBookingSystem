
package com.eventbooking.service;

import com.eventbooking.dao.CustomerDAO;
import com.eventbooking.model.Customer;
import com.eventbooking.model.enums.CustomerStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Locale;
import java.util.stream.Collectors;

public class CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService(Connection connection) {
        this.customerDAO = new CustomerDAO(connection);
    }

    // ==================== CRUD OPERATIONS ====================

    // Add Customer
    public int addCustomer(Customer customer) throws SQLException {

        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }

        Customer existingCustomer =
                customerDAO.getCustomerByEmail(customer.getEmail());

        if (existingCustomer != null) {
            throw new IllegalStateException("Email is already registered.");
        }

        return customerDAO.addCustomer(customer);
    }

    // Get Customer By ID
    public Customer getCustomerById(int customerId) throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }

        return customerDAO.getCustomerById(customerId);
    }

    // Get Customer By Email
    public Customer getCustomerByEmail(String email) throws SQLException {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid email.");
        }

        return customerDAO.getCustomerByEmail(email.trim());
    }

    // Get All Customers
    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.getAllCustomers();
    }

    // Update Customer
    public boolean updateCustomer(Customer customer) throws SQLException {

        if (customer == null || customer.getCustomerId() == null
                || customer.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Invalid customer.");
        }

        Customer existingCustomer =
                customerDAO.getCustomerByEmail(customer.getEmail());

        if (existingCustomer != null &&
                !Objects.equals(
                        existingCustomer.getCustomerId(),
                        customer.getCustomerId())) {

            throw new IllegalStateException("Email is already registered.");
        }

        return customerDAO.updateCustomer(customer);
    }

    // Delete Customer
    public boolean deleteCustomer(int customerId) throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }

        return customerDAO.deleteCustomer(customerId);
    }

    // ==================== BUSINESS OPERATIONS ====================

    // Activate Customer
    public boolean activateCustomer(int customerId) throws SQLException {

        Customer customer = getCustomerById(customerId);

        if (customer == null) {
            return false;
        }

        if (customer.getCustomerStatus() == CustomerStatus.ACTIVE) {
            return false;
        }

        customer.activate();

        return customerDAO.updateCustomer(customer);
    }

    // Deactivate Customer
    public boolean deactivateCustomer(int customerId) throws SQLException {

        Customer customer = getCustomerById(customerId);

        if (customer == null) {
            return false;
        }

        if (customer.getCustomerStatus() == CustomerStatus.INACTIVE) {
            return false;
        }

        customer.deactivate();

        return customerDAO.updateCustomer(customer);
    }

    // ==================== STREAM API OPERATIONS ====================

    // Search Customers By Name
    public List<Customer> searchCustomersByName(String name)
            throws SQLException {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }

        String keyword = name.trim().toLowerCase(Locale.ROOT);

        return getAllCustomers()
                .stream()
                .filter(customer ->
                        customer.getFirstName().toLowerCase(Locale.ROOT)
                                .contains(keyword)
                                ||
                                customer.getLastName().toLowerCase(Locale.ROOT)
                                        .contains(keyword)
                )
                .toList();
    }

    // Get Customers By Status
    public List<Customer> getCustomersByStatus(CustomerStatus status)
            throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }

        return getAllCustomers()
                .stream()
                .filter(customer ->
                        customer.getCustomerStatus() == status)
                .toList();
    }

    // Get Customers Sorted By Name
    public List<Customer> getCustomersSortedByName() throws SQLException {

        return getAllCustomers()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Customer::getFirstName,
                                String.CASE_INSENSITIVE_ORDER
                        ).thenComparing(
                                Customer::getLastName,
                                String.CASE_INSENSITIVE_ORDER
                        )
                )
                .toList();
    }

    // Get Customer Full Names
    public List<String> getCustomerFullNames() throws SQLException {

        return getAllCustomers()
                .stream()
                .map(Customer::getFullName)
                .toList();
    }

    // Group Customers By Status
    public Map<CustomerStatus, List<Customer>>
    groupCustomersByStatus() throws SQLException {

        return getAllCustomers()
                .stream()
                .collect(
                        Collectors.groupingBy(Customer::getCustomerStatus)
                );
    }

    // Get Customers Count By Status
    public Map<CustomerStatus, Long>
    getCustomerCountByStatus() throws SQLException {

        return getAllCustomers()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Customer::getCustomerStatus,
                                Collectors.counting()
                        )
                );
    }

    // ==================== STATISTICS ====================

    // Get Total Customers Count
    public int getCustomerCount() throws SQLException {
        return getAllCustomers().size();
    }

    // Get Active Customers Count
    public long getActiveCustomerCount() throws SQLException {

        return getAllCustomers()
                .stream()
                .filter(Customer::isActive)
                .count();
    }

    // Get Inactive Customers Count
    public long getInactiveCustomerCount() throws SQLException {

        return getAllCustomers()
                .stream()
                .filter(customer -> !customer.isActive())
                .count();
    }
}
