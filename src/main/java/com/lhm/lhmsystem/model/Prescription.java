package com.lhm.lhmsystem.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

// Association: Links a patient and practitioner to prescribed items.
public class Prescription {

    // Encapsulation: Keeps these details private.
    private final String prescriptionID;
    private final Patient patient;
    private final Practitioner practitioner;
    private final LocalDate prescriptionDate;
    private final LocalDate expiryDate;

    private final List<PrescriptionItem> items = new ArrayList<>();
    private final List<String> repeatIDs = new ArrayList<>();
    private int remainingRepeats;
    private PrescriptionStatus status = PrescriptionStatus.ACTIVE;

    // Starts each prescription with at least one item.
    public Prescription(String prescriptionID, Patient patient, Practitioner practitioner,
                        LocalDate prescriptionDate, LocalDate expiryDate,
                        int repeats, PrescriptionItem firstItem) {
        this.prescriptionID = Person.required(prescriptionID, "Prescription ID");
        this.patient = Objects.requireNonNull(patient);
        this.practitioner = Objects.requireNonNull(practitioner);
        this.prescriptionDate = Objects.requireNonNull(prescriptionDate);
        this.expiryDate = Objects.requireNonNull(expiryDate);
        if (expiryDate.isBefore(prescriptionDate) || repeats < 0) {
            throw new IllegalArgumentException("Check expiry date and repeats.");
        }
        remainingRepeats = repeats;
        items.add(Objects.requireNonNull(firstItem));
    }

    // Adds another medicine while the prescription is active.
    public void addItem(PrescriptionItem item) {
        if (status != PrescriptionStatus.ACTIVE) {
            throw new IllegalStateException("Prescription is not active.");
        }
        items.add(Objects.requireNonNull(item));
    }

    // Adds up all the medicines for one issue.
    public BigDecimal calculateCost() {
        BigDecimal total = BigDecimal.ZERO;
        for (PrescriptionItem item : items) {
            total = total.add(item.calculateItemCost());
        }
        return total;
    }

    // Pauses the prescription so it cannot be repeated.
    public void suspend() {
        if (status != PrescriptionStatus.ACTIVE) {
            throw new IllegalStateException("Only active prescriptions can be suspended.");
        }
        status = PrescriptionStatus.SUSPENDED;
    }

    // Stops any further repeats.
    public void cancel() {
        status = PrescriptionStatus.CANCELLED;
    }

    // Creates a separate issue without giving it extra repeats.
    public Prescription repeatPrescription(String newID, LocalDate date) {
        if (status != PrescriptionStatus.ACTIVE || remainingRepeats == 0
                || date.isBefore(prescriptionDate) || date.isAfter(expiryDate)) {
            throw new IllegalStateException("Repeat not allowed.");
        }
        String id = Person.required(newID, "Repeat ID");
        if (id.equals(prescriptionID) || repeatIDs.contains(id)) {
            throw new IllegalArgumentException("Use a new prescription ID.");
        }
        Prescription copy = new Prescription(id, patient, practitioner,
                date, expiryDate, 0, items.get(0));
        copy.items.addAll(items.subList(1, items.size()));
        repeatIDs.add(id);
        remainingRepeats--;
        return copy;
    }

    // Returns the items without allowing changes to the list.
    public List<PrescriptionItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    // Shows how many repeats are left.
    public int getRemainingRepeats() {
        return remainingRepeats;
    }

    // Returns the current prescription status.
    public PrescriptionStatus getStatus() {
        return status;
    }

    // Returns the prescription ID.
    public String getPrescriptionID() {
        return prescriptionID;
    }

    // Returns the patient.
    public Patient getPatient() {
        return patient;
    }

    // Returns the practitioner.
    public Practitioner getPractitioner() {
        return practitioner;
    }

    // Returns the prescription date.
    public LocalDate getPrescriptionDate() {
        return prescriptionDate;
    }

    // Returns the expiry date.
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
}