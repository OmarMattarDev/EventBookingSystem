
package com.eventbooking.report;

import com.eventbooking.dao.PaymentDAO;

import com.eventbooking.model.Payment;

import com.eventbooking.model.enums.PaymentMethod;
import com.eventbooking.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class PaymentReportService {

    private final PaymentDAO paymentDAO;

    public PaymentReportService(Connection connection) {

        Objects.requireNonNull(
                connection,
                "Database connection cannot be null."
        );

        this.paymentDAO = new PaymentDAO(connection);
    }

    // Get Total Number Of Payments
    public int getTotalPayments() throws SQLException {

        List<Payment> payments = paymentDAO.getAllPayments();

        return payments.size();
    }

    // Get Payment Count By Status
    public int getPaymentCountByStatus(
            PaymentStatus status) throws SQLException {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Payment status cannot be null."
            );
        }

        List<Payment> payments =
                paymentDAO.getPaymentsByStatus(status);

        return payments.size();
    }

    // Get Payment Count By Method
    public int getPaymentCountByMethod(
            PaymentMethod method) throws SQLException {

        if (method == null) {
            throw new IllegalArgumentException(
                    "Payment method cannot be null."
            );
        }

        List<Payment> payments =
                paymentDAO.getPaymentsByMethod(method);

        return payments.size();
    }

    // Get Total Amount Of Successful Payments
    public BigDecimal getTotalPaidAmount() throws SQLException {

        List<Payment> payments =
                paymentDAO.getPaymentsByStatus(PaymentStatus.PAID);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Payment payment : payments) {

            totalAmount = totalAmount.add(
                    payment.getAmount()
            );
        }

        return totalAmount;
    }

    // Get Total Amount Of Refunded Payments
    public BigDecimal getTotalRefundedAmount() throws SQLException {

        List<Payment> payments =
                paymentDAO.getPaymentsByStatus(PaymentStatus.REFUNDED);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Payment payment : payments) {

            totalAmount = totalAmount.add(
                    payment.getAmount()
            );
        }

        return totalAmount;
    }

    // Get Total Paid Amount By Payment Method
    public BigDecimal getPaidAmountByMethod(
            PaymentMethod method) throws SQLException {

        if (method == null) {
            throw new IllegalArgumentException(
                    "Payment method cannot be null."
            );
        }

        List<Payment> payments =
                paymentDAO.getPaymentsByMethod(method);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Payment payment : payments) {

            if (payment.isPaid()) {
                totalAmount = totalAmount.add(
                        payment.getAmount()
                );
            }
        }

        return totalAmount;
    }
}
