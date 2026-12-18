package com.lhm.lhmsystem.bridge;

import java.math.BigDecimal;

// Polymorphism: Cash payments depend on how much the patient hands over.
public class CashPaymentProcessor implements PaymentProcessor {

    private final BigDecimal cashReceived;
    private BigDecimal change;

    // Records the cash handed over for this transaction.
    public CashPaymentProcessor(BigDecimal cashReceived) {
        this.cashReceived = Payment.checkFee(cashReceived);
    }

    // Accepts the cash only if it covers the full bill.
    @Override
    public boolean pay(BigDecimal amount) {
        if (change != null || amount == null || amount.signum() <= 0
                || cashReceived.compareTo(amount) < 0) {
            return false;
        }
        change = cashReceived.subtract(amount);
        return true;
    }

    // Shows the change due after a successful cash payment.
    public BigDecimal calculateChange() {
        if (change == null) {
            throw new IllegalStateException("No cash payment has been made.");
        }
        return change;
    }
}