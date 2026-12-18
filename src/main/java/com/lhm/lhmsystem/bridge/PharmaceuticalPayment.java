package com.lhm.lhmsystem.bridge;

import java.math.BigDecimal;

// Inheritance: PharmaceuticalPayment uses the payment steps in Payment.
public class PharmaceuticalPayment extends Payment {

    private final int quantity;
    private final BigDecimal unitPrice;

    // Saves the details used to work out this bill.
    public PharmaceuticalPayment(String paymentID, PaymentProcessor processor,
            int quantity,
            BigDecimal unitPrice) {
        super(paymentID, processor);
        if (quantity < 1) {
            throw new IllegalArgumentException("Enter at least one unit.");
        }
        this.quantity = quantity;
        this.unitPrice = checkFee(unitPrice);
    }

    // Polymorphism: Multiplies the unit price by the quantity.
    @Override
    public BigDecimal calculateAmount() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    // Returns the quantity.
    public int getQuantity() {
        return quantity;
    }

    // Returns the unit price.
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
}