package com.lhm.lhmsystem.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

// Abstraction: Operations and consultations share these details.
public abstract class TreatmentItem {

    // Encapsulation: The details are read through getters.
    private final String itemID;
    private final String description;
    private final LocalDate treatmentDate;

    // Checks the item ID, description and treatment date before saving them.
    protected TreatmentItem(String itemID, String description,
                            LocalDate treatmentDate) {
        this.itemID = Person.required(itemID, "Item ID");
        this.description = Person.required(description, "Description");
        this.treatmentDate = Objects.requireNonNull(treatmentDate,
                "A treatment date is required.");
    }

    // Returns the treatment item ID.
    public String getItemID() {
        return itemID;
    }

    // Returns a description of the treatment item.
    public String getDescription() {
        return description;
    }

    // Returns the date of the treatment.
    public LocalDate getTreatmentDate() {
        return treatmentDate;
    }

    // Abstraction: Each type of treatment works out its own cost.
    public abstract BigDecimal calculateCost();
}