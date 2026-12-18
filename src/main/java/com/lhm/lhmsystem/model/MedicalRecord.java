package com.lhm.lhmsystem.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Stores a patient's medical history and allergies.
public class MedicalRecord {

    // Encapsulation: Keeps the history and allergy lists private.
    private final String recordID;
    private final List<String> medicalHistory = new ArrayList<>();
    private final List<String> allergies = new ArrayList<>();
    private Patient patient;

    // Creates a record with an empty history and allergy list.
    public MedicalRecord(String recordID) {
        this.recordID = Person.required(recordID, "Record ID");
    }

    // Association: Stops two patients from sharing the same record.
    void assignTo(Patient owner) {
        Objects.requireNonNull(owner);
        if (owner.getMedicalRecord() != this || patient != null) {
            throw new IllegalStateException("Cannot assign this record.");
        }
        patient = owner;
    }

    // Returns the medical record ID.
    public String getRecordID() {
        return recordID;
    }

    // Encapsulation: Returns a copy so changes won't affect the saved history.
    public List<String> getMedicalHistory() {
        return new ArrayList<>(medicalHistory);
    }

    // Returns a copy of the patient's allergy list.
    public List<String> getAllergies() {
        return new ArrayList<>(allergies);
    }

    // Checks that the history entry has text before saving it.
    public void addEntry(String entry) {
        medicalHistory.add(Person.required(entry, "History entry"));
    }

    // Checks that the allergy name has text before adding it.
    public void addAllergy(String allergy) {
        allergies.add(Person.required(allergy, "Allergy"));
    }

    // Displays the record ID, medical history and allergies.
    public void printRecord() {
        System.out.println("Record ID: " + recordID);
        System.out.println("Medical History: " + medicalHistory);
        System.out.println("Allergies: " + allergies);
    }
}