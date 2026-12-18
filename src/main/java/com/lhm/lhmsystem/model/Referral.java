package com.lhm.lhmsystem.model;

import java.time.LocalDate;
import java.util.Objects;

// Association: Links a practitioner to the other medical centre.
public class Referral {

    // Encapsulation: Keeps these details private.
    private final String referralID;
    private final ReferralDirection direction;
    private final MedicalCentre centre;
    private final Practitioner practitioner;
    private final String reason;
    private final LocalDate date;

    // Records where the referral came from or where it is going.
    public Referral(String referralID, ReferralDirection direction,
                    MedicalCentre centre, Practitioner practitioner,
                    String reason, LocalDate date) {
        this.referralID = Person.required(referralID, "Referral ID");
        this.direction = Objects.requireNonNull(direction);
        this.centre = Objects.requireNonNull(centre);
        this.practitioner = Objects.requireNonNull(practitioner);
        this.reason = Person.required(reason, "Reason");
        this.date = Objects.requireNonNull(date);
    }

    // Adds this referral to the patient's course.
    public void record(TreatmentCourse course) {
        course.addReferral(this);
    }

    // Returns the referral ID.
    public String getReferralID() {
        return referralID;
    }

    // Returns the direction.
    public ReferralDirection getDirection() {
        return direction;
    }

    // Returns the centre.
    public MedicalCentre getCentre() {
        return centre;
    }

    // Returns the practitioner.
    public Practitioner getPractitioner() {
        return practitioner;
    }

    // Returns the reason.
    public String getReason() {
        return reason;
    }

    // Returns the date.
    public LocalDate getDate() {
        return date;
    }
}