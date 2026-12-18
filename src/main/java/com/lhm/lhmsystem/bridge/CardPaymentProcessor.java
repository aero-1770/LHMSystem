package com.lhm.lhmsystem.bridge;

import java.math.BigDecimal;

// Polymorphism: Uses a simulated card approval for one transaction.
public class CardPaymentProcessor implements PaymentProcessor {

    private final String transactionReference;
    private final boolean approved;
    private boolean used;

    // Saves a test reference and the simulated approval result.
    public CardPaymentProcessor(String transactionReference, boolean approved) {
        this.transactionReference = transactionReference;
        this.approved = approved;
    }

    // Checks the reference, approval and whether it has already been used.
    public boolean validateTransaction() {
        return approved && !used && transactionReference != null
                && !transactionReference.trim().isEmpty();
    }

    // Accepts an approved card transaction once.
    @Override
    public boolean pay(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || !validateTransaction()) {
            return false;
        }
        used = true;
        return true;
    }

    // Returns the reference for the simulated transaction.
    public String getTransactionReference() {
        return transactionReference;
    }
}