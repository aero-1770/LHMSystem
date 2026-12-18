package com.lhm.lhmsystem.model;

import java.time.LocalDateTime;
import java.util.Objects;

// Tracks an appointment from the initial request to confirmation or cancellation.
public class Appointment {

    // Keeps a cancelled appointment separate from a pending one.
    public enum Status {
        PENDING, CONFIRMED, CANCELLED
    }

    // Encapsulation: The appointment methods control changes to its status.
    private final String appointmentID;
    private final LocalDateTime appointmentTime;
    private final String appointmentType;
    private Status status = Status.PENDING;

    // Association: A patient requests an appointment first.
    private final Patient patient;
    private Practitioner practitioner;

    // Creates a pending appointment for the patient.
    public Appointment(String appointmentID, LocalDateTime appointmentTime,
                       String appointmentType, Patient patient) {
        this.appointmentID = Person.required(appointmentID, "Appointment ID");
        this.appointmentTime = Objects.requireNonNull(appointmentTime);
        this.appointmentType = Person.required(appointmentType, "Appointment type");
        this.patient = Objects.requireNonNull(patient);
    }

    // Checks if the appointment is pending and the practitioner is available.
    public void setPractitioner(Practitioner practitioner) {
        if (status != Status.PENDING) {
            throw new IllegalStateException("Only pending appointments can be assigned.");
        }
        if (practitioner == null || !practitioner.isAvailable()) {
            throw new IllegalArgumentException("Choose an available practitioner.");
        }
        this.practitioner = practitioner;
    }

    // Checks availability again before confirming the appointment.
    public void confirm() {
        if (status != Status.PENDING || practitioner == null
                || !practitioner.isAvailable()) {
            throw new IllegalStateException("Cannot confirm this appointment.");
        }
        status = Status.CONFIRMED;
    }

    // Marks the appointment as cancelled and keeps its details.
    public void cancel() {
        status = Status.CANCELLED;
    }

    // Checks if the appointment has been confirmed.
    public boolean isConfirmed() {
        return status == Status.CONFIRMED;
    }

    // Shows whether the appointment is pending, confirmed or cancelled.
    public Status getStatus() {
        return status;
    }

    // Returns the appointment ID.
    public String getAppointmentID() {
        return appointmentID;
    }

    // Returns the date and time of the appointment.
    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    // Returns the appointment type, such as walk-in or online.
    public String getAppointmentType() {
        return appointmentType;
    }

    // Returns the patient who requested the appointment.
    public Patient getPatient() {
        return patient;
    }

    // Returns the assigned practitioner, or null if no one is assigned.
    public Practitioner getPractitioner() {
        return practitioner;
    }
}