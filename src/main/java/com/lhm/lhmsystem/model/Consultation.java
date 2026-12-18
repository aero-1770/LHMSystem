package com.lhm.lhmsystem.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// Inheritance: Consultation gets its ID, description and date from TreatmentItem.
public class Consultation extends TreatmentItem {

    // Encapsulation: Keeps these details private.
    private final BigDecimal sessionFee;

    // Sets up the consultation and checks the fee.
    public Consultation(String itemID, String description, LocalDate treatmentDate,
                        BigDecimal sessionFee) {
        super(itemID, description, treatmentDate);
        if (sessionFee == null || sessionFee.signum() < 0) {
            throw new IllegalArgumentException("Enter a fee of zero or more.");
        }
        this.sessionFee = sessionFee;
    }

    // Polymorphism: Uses the session fee for this treatment.
    @Override
    public BigDecimal calculateCost() {
        return sessionFee;
    }

    // Returns the session fee.
    public BigDecimal getSessionFee() {
        return sessionFee;
    }
}