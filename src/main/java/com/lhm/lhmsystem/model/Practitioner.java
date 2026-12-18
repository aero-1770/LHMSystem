package com.lhm.lhmsystem.model;

// Inheritance: Practitioner gets the common details from Person.
public class Practitioner extends Person {

    // Encapsulation: Keeps job details and availability private.
    private final String specialty;
    private final String jobTitle;
    private boolean available = true;

    // Saves the practitioner's details and checks their specialty and job title.
    public Practitioner(String personID, String name, String phoneNumber,
                        String email, String specialty, String jobTitle) {
        // Inheritance: Person saves the shared personal details.
        super(personID, name, phoneNumber, email);
        this.specialty = required(specialty, "Specialty");
        this.jobTitle = required(jobTitle, "Job title");
    }

    // Returns the practitioner's area of specialisation.
    public String getSpecialty() {
        return specialty;
    }

    // Returns the practitioner's job title.
    public String getJobTitle() {
        return jobTitle;
    }

    // Checks if the practitioner can take an appointment.
    public boolean isAvailable() {
        return available;
    }

    // Encapsulation: Lets the system update the practitioner's availability.
    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Polymorphism: Returns "Practitioner" for this role.
    @Override
    public String getRole() {
        return "Practitioner";
    }
}