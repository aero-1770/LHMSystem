package com.lhm.lhmsystem.bridge;

import java.math.BigDecimal;

// Inheritance: VaccinationPayment uses the payment steps in Payment.
public class VaccinationPayment extends Payment {

    private final BigDecimal administrationFee;
    private final BigDecimal vaccineCost;

    // Saves the details used to work out this bill.
    public VaccinationPayment(String paymentID, PaymentProcessor processor,
            BigDecimal administrationFee,
            BigDecimal vaccineCost) {
        super(paymentID, processor);
        this.administrationFee = checkFee(administrationFee);
        this.vaccineCost = checkFee(vaccineCost);
    }

    // Polymorphism: Adds the vaccine price and the fee for giving it.
    @Override
    public BigDecimal calculateAmount() {
        return administrationFee.add(vaccineCost);
    }

    // Returns the administration fee.
    public BigDecimal getAdministrationFee() {
        return administrationFee;
    }

    // Returns the vaccine cost.
    public BigDecimal getVaccineCost() {
        return vaccineCost;
    }
}