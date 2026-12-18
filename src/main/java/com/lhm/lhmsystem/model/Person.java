package com.lhm.lhmsystem.model;

// Abstraction: All three roles share these details.
public abstract class Person {

    // Encapsulation: These details can only be read through getters.
    private final String personID;
    private final String name;
    private final String phoneNumber;
    private final String email;

    // Saves the personal details shared by all three roles.
    protected Person(String personID, String name,
                     String phoneNumber, String email) {
        this.personID = required(personID, "Person ID");
        this.name = required(name, "Name");
        this.phoneNumber = phoneNumber;
        this.email = email;
    }

    // Rejects blank details and removes spaces at both ends.
    protected static String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }

    // Returns the person's ID.
    public String getPersonID() {
        return personID;
    }

    // Returns the person's name.
    public String getName() {
        return name;
    }

    // Returns the person's phone number.
    public String getPhoneNumber() {
        return phoneNumber;
    }

    // Returns the person's email address.
    public String getEmail() {
        return email;
    }

    // Abstraction: Each subclass decides which role to return.
    public abstract String getRole();
}