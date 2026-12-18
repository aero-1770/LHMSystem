package com.lhm.lhmsystem.model;

// Stores the contact details of another medical centre.
public class MedicalCentre {

    // Encapsulation: Keeps these details private.
    private final String centreID;
    private final String name;
    private final String address;
    private final String phoneNumber;

    // Checks the details needed to contact the centre.
    public MedicalCentre(String centreID, String name, String address, String phoneNumber) {
        this.centreID = Person.required(centreID, "Centre ID");
        this.name = Person.required(name, "Centre name");
        this.address = Person.required(address, "Address");
        this.phoneNumber = Person.required(phoneNumber, "Phone number");
    }

    // Shows the centre name, address and phone number together.
    public String getContactDetails() {
        return name + ", " + address + ", " + phoneNumber;
    }

    // Returns the centre ID.
    public String getCentreID() {
        return centreID;
    }

    // Returns the name.
    public String getName() {
        return name;
    }

    // Returns the address.
    public String getAddress() {
        return address;
    }

    // Returns the phone number.
    public String getPhoneNumber() {
        return phoneNumber;
    }
}