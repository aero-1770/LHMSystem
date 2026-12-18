package com.lhm.lhmsystem.bridge;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import com.lhm.lhmsystem.model.PaymentStatus;

// Abstraction: All medical payments share these details and steps.
public abstract class Payment {

    // Encapsulation: Only a successful payment gets a payment date.
    private final String paymentID;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private PaymentStatus status = PaymentStatus.PENDING;

    // Aggregation: The processor is created separately from the payment.
    private PaymentProcessor processor;

    // Sets up a pending payment with the chosen payment method.
    protected Payment(String paymentID, PaymentProcessor processor) {
        this.paymentID = required(paymentID);
        this.processor = Objects.requireNonNull(processor);
    }

    // Checks that an ID or description has been entered.
    protected static String required(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter a value.");
        }
        return value.trim();
    }

    // Checks that a fee is valid and uses whole pennies.
    protected static BigDecimal checkFee(BigDecimal fee) {
        if (fee == null || fee.signum() < 0 || fee.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Check the fee and decimal places.");
        }
        return fee.setScale(2);
    }

    // Abstraction: Each medical service works out its own charge.
    public abstract BigDecimal calculateAmount();

    // Bridge: Changes how the bill is paid without changing its cost.
    public final void setProcessor(PaymentProcessor processor) {
        if (status == PaymentStatus.PAID) {
            throw new IllegalStateException("This bill has already been paid.");
        }
        this.processor = Objects.requireNonNull(processor);
        status = PaymentStatus.PENDING;
    }

    // Bridge: Passes the charge to the chosen processor only once per attempt.
    public final boolean processPayment() {
        if (status == PaymentStatus.PAID) {
            throw new IllegalStateException("This bill has already been paid.");
        }
        amount = checkFee(calculateAmount());
        boolean accepted = amount.signum() > 0 && processor.pay(amount);
        updateStatus(accepted);
        return accepted;
    }

    // Records the result and saves the date only if payment succeeded.
    private void updateStatus(boolean accepted) {
        status = accepted ? PaymentStatus.PAID : PaymentStatus.FAILED;
        paymentDate = accepted ? LocalDate.now() : null;
    }

    // Returns the ID used to identify the bill.
    public String getPaymentID() {
        return paymentID;
    }

    // Shows the amount before or after payment.
    public BigDecimal getAmount() {
        return amount == null ? calculateAmount() : amount;
    }

    // Returns the date paid, or null if the bill is unpaid.
    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    // Shows whether the payment is pending, paid or failed.
    public PaymentStatus getStatus() {
        return status;
    }
}