package com.lhm.lhmsystem.model;

import java.time.LocalDate;
import java.util.Objects;

// Inheritance: Patient gets the common details from Person.
public class Patient extends Person {

    // Encapsulation: Keeps the patient's birth date and gender private.
    private final LocalDate dateOfBirth;
    private final String gender;

    // Association: Each patient has one medical record.
    private final MedicalRecord medicalRecord;

    // Creates a patient and links them to their medical record.
    public Patient(String personID, String name, String phoneNumber,
                   String email, LocalDate dateOfBirth, String gender,
                   MedicalRecord medicalRecord) {
        // Inheritance: Person saves the shared personal details.
        super(personID, name, phoneNumber, email);

        // A patient's date of birth cannot be in the future.
        if (dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Enter a valid date of birth.");
        }
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.medicalRecord = Objects.requireNonNull(medicalRecord,
                "A medical record is required.");
        medicalRecord.assignTo(this);
    }

    // Returns the patient's date of birth.
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    // Returns the patient's recorded gender.
    public String getGender() {
        return gender;
    }

    // Association: Returns the medical record linked to this patient.
    public MedicalRecord getMedicalRecord() {
        return medicalRecord;
    }

    // Polymorphism: Returns "Patient" when getRole() is called on a patient.
    @Override
    public String getRole() {
        return "Patient";
    }

    // Association: A patient can have more than one insurance policy.
    private final java.util.List<InsurancePolicy> policies = new java.util.ArrayList<>();

    // Adds a policy only if it belongs to this patient.
    public void addPolicy(InsurancePolicy policy) {
        if (policy.getPatient() != this || policies.contains(policy)) {
            throw new IllegalArgumentException("Check the policy owner or duplicate policy.");
        }
        policies.add(policy);
    }

    // Checks whether any of the patient's policies are active.
    public boolean hasInsurance() {
        return policies.stream().anyMatch(InsurancePolicy::isActive);
    }

    // Shows the policies without allowing changes to the original list.
    public java.util.List<InsurancePolicy> getPolicies() {
        return java.util.Collections.unmodifiableList(policies);
    }
}