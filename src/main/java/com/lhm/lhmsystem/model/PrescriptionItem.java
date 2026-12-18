package com.lhm.lhmsystem.model;

import java.math.BigDecimal;
import java.util.Objects;

// Association: Links a medicine to the instructions on a prescription.
public class PrescriptionItem {

    // Encapsulation: Keeps these details private.
    private final Medicine medicine;
    private final String dosage;
    private final String frequency;
    private final int quantity;
    private final int durationDays;

    // Checks that the quantity and duration are both positive.
    public PrescriptionItem(Medicine medicine, String dosage, String frequency,
                            int quantity, int durationDays) {
        this.medicine = Objects.requireNonNull(medicine);
        this.dosage = Person.required(dosage, "Dosage");
        this.frequency = Person.required(frequency, "Frequency");
        if (quantity < 1 || durationDays < 1) {
            throw new IllegalArgumentException("Check quantity and duration.");
        }
        this.quantity = quantity;
        this.durationDays = durationDays;
    }

    // Shows the instructions recorded by the practitioner.
    public String getDosageInstructions() {
        return dosage + ", " + frequency + " for " + durationDays + " days";
    }

    // Uses the total quantity prescribed, including all days.
    public BigDecimal calculateItemCost() {
        return medicine.calculateCost(quantity);
    }

    // Returns the medicine.
    public Medicine getMedicine() {
        return medicine;
    }

    // Returns the dosage.
    public String getDosage() {
        return dosage;
    }

    // Returns the frequency.
    public String getFrequency() {
        return frequency;
    }

    // Returns the quantity.
    public int getQuantity() {
        return quantity;
    }

    // Returns the duration days.
    public int getDurationDays() {
        return durationDays;
    }
}