package com.lhm.lhmsystem.bridge;

import java.math.BigDecimal;

// Inheritance: DiagnosticPayment uses the payment steps in Payment.
public class DiagnosticPayment extends Payment {

    private final String testType;
    private final BigDecimal testCost;
    private final BigDecimal laboratoryFee;

    // Saves the details used to work out this bill.
    public DiagnosticPayment(String paymentID, PaymentProcessor processor,
            String testType,
            BigDecimal testCost,
            BigDecimal laboratoryFee) {
        super(paymentID, processor);
        this.testType = required(testType);
        this.testCost = checkFee(testCost);
        this.laboratoryFee = checkFee(laboratoryFee);
    }

    // Polymorphism: Adds the test cost and laboratory fee.
    @Override
    public BigDecimal calculateAmount() {
        return testCost.add(laboratoryFee);
    }

    // Returns the test type.
    public String getTestType() {
        return testType;
    }

    // Returns the test cost.
    public BigDecimal getTestCost() {
        return testCost;
    }

    // Returns the laboratory fee.
    public BigDecimal getLaboratoryFee() {
        return laboratoryFee;
    }
}