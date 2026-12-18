package com.lhm.lhmsystem.model;

import java.math.BigDecimal;

// Keeps the estimated cost separate from the actual treatment charges.
public class TreatmentCost {

    // Encapsulation: All costs are checked before they are saved.
    private BigDecimal estimatedCost;
    private BigDecimal overallCost = BigDecimal.ZERO;
    private BigDecimal originalCost = BigDecimal.ZERO;
    private BigDecimal extraCharge = BigDecimal.ZERO;
    private BigDecimal additionalCost = BigDecimal.ZERO;

    // Sets the estimate and starts the actual charges at zero.
    public TreatmentCost(BigDecimal estimatedCost) {
        this.estimatedCost = checkCost(estimatedCost);
    }

    // Checks that the amount is present and isn't negative.
    private BigDecimal checkCost(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("Enter a cost of zero or more.");
        }
        return amount;
    }

    // Updates the estimate without changing the actual charges.
    public void setEstimatedCost(BigDecimal cost) {
        estimatedCost = checkCost(cost);
    }

    // Sets the base treatment cost and updates the total.
    public void setOriginalCost(BigDecimal cost) {
        originalCost = checkCost(cost);
        overallCost = calculateTotal();
    }

    // Adds an extra fee, such as a restart fee, and updates the total.
    public void addExtraCharge(BigDecimal charge) {
        extraCharge = extraCharge.add(checkCost(charge));
        overallCost = calculateTotal();
    }

    // Adds the cost of extra services and updates the total.
    public void addAdditionalCost(BigDecimal cost) {
        additionalCost = additionalCost.add(checkCost(cost));
        overallCost = calculateTotal();
    }

    // Adds the base cost and both types of charges, leaving out the estimate.
    public BigDecimal calculateTotal() {
        return originalCost.add(extraCharge).add(additionalCost);
    }

    // Saves the total only if it matches the current charges.
    public void setOverallCost(BigDecimal total) {
        if (checkCost(total).compareTo(calculateTotal()) != 0) {
            throw new IllegalArgumentException("The total does not match the charges.");
        }
        overallCost = total;
    }

    // Returns the estimated cost of treatment.
    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    // Returns the base cost before any extra charges.
    public BigDecimal getOriginalCost() {
        return originalCost;
    }

    // Returns the extra fees added so far.
    public BigDecimal getExtraCharge() {
        return extraCharge;
    }

    // Returns the total cost of additional services.
    public BigDecimal getAdditionalCost() {
        return additionalCost;
    }

    // Returns the latest total including all charges.
    public BigDecimal getOverallCost() {
        return overallCost;
    }
}