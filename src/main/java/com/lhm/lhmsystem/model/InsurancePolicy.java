package com.lhm.lhmsystem.model;

import java.math.BigDecimal;
import java.util.Objects;

// Association: Links a patient to their insurance provider.
public class InsurancePolicy {

    // Encapsulation: Keeps these details private.
    private final String policyNumber;
    private final Patient patient;
    private final InsuranceProvider provider;
    private final BigDecimal surchargePercentage;
    private final BigDecimal amountCovered;
    private boolean active;

    // Checks the policy details before registering with the insurer.
    public InsurancePolicy(String policyNumber, Patient patient, InsuranceProvider provider,
                           BigDecimal surchargePercentage, BigDecimal amountCovered,
                           boolean active) {
        this.policyNumber = Person.required(policyNumber, "Policy number");
        this.patient = Objects.requireNonNull(patient);
        this.provider = Objects.requireNonNull(provider);
        if (surchargePercentage.signum() < 0 || amountCovered.signum() < 0) {
            throw new IllegalArgumentException("Negative policy values are not allowed.");
        }
        this.surchargePercentage = surchargePercentage;
        this.amountCovered = amountCovered;
        this.active = active;
        provider.register(this);
    }

    // Calculates the percentage charge on the amount passed in.
    public BigDecimal calculateSurcharge(BigDecimal amount) {
        if (!active) {
            throw new IllegalStateException("Policy is inactive.");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Invalid amount.");
        }
        return amount.multiply(surchargePercentage).movePointLeft(2)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }

    // Checks if the policy is active.
    public boolean isActive() {
        return active;
    }

    // Updates the policy when coverage starts or ends.
    public void setActive(boolean active) {
        this.active = active;
    }

    // Returns the policy number.
    public String getPolicyNumber() {
        return policyNumber;
    }

    // Returns the patient.
    public Patient getPatient() {
        return patient;
    }

    // Returns the provider.
    public InsuranceProvider getProvider() {
        return provider;
    }

    // Returns the surcharge percentage.
    public BigDecimal getSurchargePercentage() {
        return surchargePercentage;
    }

    // Returns the amount covered.
    public BigDecimal getAmountCovered() {
        return amountCovered;
    }
}