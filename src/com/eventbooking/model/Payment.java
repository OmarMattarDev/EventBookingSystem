
package com.eventbooking.model;

import com.eventbooking.model.enums.PaymentMethod;
import com.eventbooking.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

public class Payment {

    // Fields
    private Integer paymentId;
    private Integer bookingId;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private BigDecimal amount;
    private String paymentReference;
    private LocalDateTime paymentDate;

    // Constructor for new payments
    public Payment(Integer bookingId, PaymentMethod paymentMethod,
                   BigDecimal amount) {

        setBookingId(bookingId);
        setPaymentMethod(paymentMethod);
        setAmount(amount);

        this.paymentStatus = PaymentStatus.PENDING;
    }

    // Constructor for database mapping
    public Payment(Integer paymentId, Integer bookingId,
                   PaymentMethod paymentMethod,
                   PaymentStatus paymentStatus,
                   BigDecimal amount, String paymentReference,
                   LocalDateTime paymentDate) {

        if (paymentId == null || paymentId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid payment ID.");
        }

        this.paymentId = paymentId;

        setBookingId(bookingId);
        setPaymentMethod(paymentMethod);
        setPaymentStatus(paymentStatus);
        setAmount(amount);
        setPaymentReference(paymentReference);
        setPaymentDate(paymentDate);
    }

    // Getters
    public Integer getPaymentId() {
        return paymentId;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    // Setters
    public void setBookingId(Integer bookingId) {
        if (bookingId == null || bookingId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid booking ID.");
        }

        this.bookingId = bookingId;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        if (paymentMethod == null) {
            throw new IllegalArgumentException(
                    "Payment method cannot be null.");
        }

        this.paymentMethod = paymentMethod;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        if (paymentStatus == null) {
            throw new IllegalArgumentException(
                    "Payment status cannot be null.");
        }

        this.paymentStatus = paymentStatus;
    }

    public void setAmount(BigDecimal amount) {
        validateAmount(amount);

        this.amount = amount.setScale(
                2, RoundingMode.UNNECESSARY);
    }

    public void setPaymentReference(String paymentReference) {
        validatePaymentReference(paymentReference);

        this.paymentReference = paymentReference == null
                ? null : paymentReference.trim();
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    // Validation Methods
    private void validateAmount(BigDecimal amount) {

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }

        try {
            BigDecimal normalizedAmount = amount.setScale(
                    2, RoundingMode.UNNECESSARY);

            if (normalizedAmount.precision() > 10) {
                throw new IllegalArgumentException(
                        "Amount exceeds DECIMAL(10,2) limit.");
            }

        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than 2 decimal places.", e);
        }
    }

    private void validatePaymentReference(String paymentReference) {

        if (paymentReference == null) {
            return;
        }

        if (paymentReference.isBlank()) {
            throw new IllegalArgumentException(
                    "Payment reference cannot be blank.");
        }

        if (paymentReference.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Payment reference cannot exceed 100 characters.");
        }
    }

    // Business Methods
    public boolean isPending() {
        return paymentStatus == PaymentStatus.PENDING;
    }

    public boolean isPaid() {
        return paymentStatus == PaymentStatus.PAID;
    }

    public boolean isFailed() {
        return paymentStatus == PaymentStatus.FAILED;
    }

    public boolean isRefunded() {
        return paymentStatus == PaymentStatus.REFUNDED;
    }

    public void markAsPaid(String paymentReference) {

        setPaymentReference(paymentReference);

        paymentStatus = PaymentStatus.PAID;
        paymentDate = LocalDateTime.now();
    }

    public void markAsFailed() {
        paymentStatus = PaymentStatus.FAILED;
    }

    public void refund() {

        if (paymentStatus != PaymentStatus.PAID) {
            throw new IllegalStateException(
                    "Only paid payments can be refunded.");
        }

        paymentStatus = PaymentStatus.REFUNDED;
    }

    // Object Methods
    @Override
    public String toString() {
        return "Payment{" +
                "paymentId=" + paymentId +
                ", bookingId=" + bookingId +
                ", paymentMethod=" + paymentMethod +
                ", paymentStatus=" + paymentStatus +
                ", amount=" + amount +
                ", paymentReference='" + paymentReference + '\'' +
                ", paymentDate=" + paymentDate +
                '}';
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Payment)) {
            return false;
        }

        Payment payment = (Payment) obj;

        return paymentId != null
                && paymentId.equals(payment.paymentId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(paymentId);
    }
}
