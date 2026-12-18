package com.lhm.lhmsystem.model;

import java.math.BigDecimal;

// Stores the details and price of one medicine.
public class Medicine {

    // Encapsulation: Keeps these details private.
    private final String medicineID;
    private final String name;
    private final String type;
    private final BigDecimal pricePerUnit;
    private final String description;

    // Saves the medicine details after checking its unit price.
    public Medicine(String medicineID, String name, String type,
                    BigDecimal pricePerUnit, String description) {
        this.medicineID = Person.required(medicineID, "Medicine ID");
        this.name = Person.required(name, "Name");
        this.type = Person.required(type, "Type");
        if (pricePerUnit == null || pricePerUnit.signum() < 0) {
            throw new IllegalArgumentException("Invalid unit price.");
        }
        this.pricePerUnit = pricePerUnit;
        this.description = Person.required(description, "Description");
    }

    // Multiplies the price of one unit by the quantity.
    public BigDecimal calculateCost(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        return pricePerUnit.multiply(BigDecimal.valueOf(quantity));
    }

    // Shows the name, type and description together.
    public String getMedicineDetails() {
        return name + " (" + type + ") - " + description;
    }

    // Returns the medicine ID.
    public String getMedicineID() {
        return medicineID;
    }

    // Returns the name.
    public String getName() {
        return name;
    }

    // Returns the type.
    public String getType() {
        return type;
    }

    // Returns the price per unit.
    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }

    // Returns the description.
    public String getDescription() {
        return description;
    }
}