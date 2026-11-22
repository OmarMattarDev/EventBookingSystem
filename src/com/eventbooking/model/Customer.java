
package com.eventbooking.model;

import com.eventbooking.model.enums.CustomerStatus;

import java.time.LocalDateTime;
import java.util.Objects;

public class Customer {

    // Fields
    private Integer customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private CustomerStatus customerStatus;
    private LocalDateTime registrationDate;

    // Constructor for new customers
    public Customer(String firstName, String lastName,
                    String email, String phoneNumber) {

        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPhoneNumber(phoneNumber);

        this.customerStatus = CustomerStatus.ACTIVE;
        this.registrationDate = LocalDateTime.now();
    }

    // Constructor for database mapping
    public Customer(Integer customerId, String firstName,
                    String lastName, String email, String phoneNumber,
                    CustomerStatus customerStatus,
                    LocalDateTime registrationDate) {

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID.");
        }

        this.customerId = customerId;

        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPhoneNumber(phoneNumber);
        setCustomerStatus(customerStatus);

        validateRegistrationDate(registrationDate);
        this.registrationDate = registrationDate;
    }

    // Getters
    public Integer getCustomerId() {
        return customerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public CustomerStatus getCustomerStatus() {
        return customerStatus;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }

    // Setters
    public void setFirstName(String firstName) {
        validateName(firstName, "First name");
        this.firstName = firstName.trim();
    }

    public void setLastName(String lastName) {
        validateName(lastName, "Last name");
        this.lastName = lastName.trim();
    }

    public void setEmail(String email) {
        validateEmail(email);
        this.email = email.trim().toLowerCase();
    }

    public void setPhoneNumber(String phoneNumber) {
        validatePhoneNumber(phoneNumber);
        this.phoneNumber = phoneNumber == null
                ? null : phoneNumber.trim();
    }

    public void setCustomerStatus(CustomerStatus customerStatus) {
        if (customerStatus == null) {
            throw new IllegalArgumentException(
                    "Customer status cannot be null.");
        }

        this.customerStatus = customerStatus;
    }

    // Validation Methods
    private void validateName(String name, String fieldName) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty.");
        }

        if (name.trim().length() < 2 || name.trim().length() > 50) {
            throw new IllegalArgumentException(
                    fieldName + " must be between 2 and 50 characters.");
        }
    }

    private void validateEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email cannot be empty.");
        }

        String trimmedEmail = email.trim();

        if (trimmedEmail.length() > 100
                || !trimmedEmail.contains("@")
                || !trimmedEmail.contains(".")
                || trimmedEmail.indexOf("@") == 0
                || trimmedEmail.lastIndexOf(".") < trimmedEmail.indexOf("@")
                || trimmedEmail.contains(" ")) {

            throw new IllegalArgumentException("Invalid email address.");
        }
    }

    private void validatePhoneNumber(String phoneNumber) {

        if (phoneNumber == null) {
            return;
        }

        String trimmedPhone = phoneNumber.trim();

        if (trimmedPhone.length() < 7
                || trimmedPhone.length() > 20) {

            throw new IllegalArgumentException(
                    "Phone number must be between 7 and 20 characters.");
        }

        int startIndex = trimmedPhone.startsWith("+") ? 1 : 0;

        if (startIndex == trimmedPhone.length()) {
            throw new IllegalArgumentException("Invalid phone number.");
        }

        for (int i = startIndex; i < trimmedPhone.length(); i++) {
            if (!Character.isDigit(trimmedPhone.charAt(i))) {
                throw new IllegalArgumentException(
                        "Phone number must contain only digits and an optional +.");
            }
        }
    }

    private void validateRegistrationDate(LocalDateTime date) {

        if (date == null || date.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Invalid registration date.");
        }
    }

    // Business Methods
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public boolean isActive() {
        return customerStatus == CustomerStatus.ACTIVE;
    }

    public void activate() {
        customerStatus = CustomerStatus.ACTIVE;
    }

    public void deactivate() {
        customerStatus = CustomerStatus.INACTIVE;
    }

    // Object Methods
    @Override
    public String toString() {
        return "Customer{" +
                "customerId=" + customerId +
                ", fullName='" + getFullName() + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", customerStatus=" + customerStatus +
                ", registrationDate=" + registrationDate +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Customer)) {
            return false;
        }

        Customer customer = (Customer) obj;

        return customerId != null
                && customerId.equals(customer.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(customerId);
    }
}
