package com.lhm.lhmsystem.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// Inheritance: Operation gets its ID, description and date from TreatmentItem.
public class Operation extends TreatmentItem {

    // Encapsulation: Keeps these details private.
    private final String procedureName;
    private final BigDecimal theatreCost;

    // Sets up the operation and checks the fee.
    public Operation(String itemID, String description, LocalDate treatmentDate,
                        String procedureName, BigDecimal theatreCost) {
        super(itemID, description, treatmentDate);
        this.procedureName = Person.required(procedureName, "Procedure name");
        if (theatreCost == null || theatreCost.signum() < 0) {
            throw new IllegalArgumentException("Enter a fee of zero or more.");
        }
        this.theatreCost = theatreCost;
    }

    // Polymorphism: Uses the theatre cost for this treatment.
    @Override
    public BigDecimal calculateCost() {
        return theatreCost;
    }

    // Returns the procedure name.
    public String getProcedureName() {
        return procedureName;
    }

    // Returns the theatre cost.
    public BigDecimal getTheatreCost() {
        return theatreCost;
    }
}