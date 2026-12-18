package com.lhm.lhmsystem.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

// Association: Each course has a patient, a lead practitioner and at least one item.
public class TreatmentCourse {

    // Encapsulation: Keeps these details private.
    private final String courseID;
    private final Patient patient;
    private final Practitioner practitioner;

    private final TreatmentCost cost = new TreatmentCost(BigDecimal.ZERO);
    private final List<TreatmentItem> items = new ArrayList<>();
    private final List<ClinicalReport> reports = new ArrayList<>();
    private final List<Referral> referrals = new ArrayList<>();
    private final java.util.Map<Prescription, TreatmentItem> prescriptions =
            new java.util.LinkedHashMap<>();
    private final List<Prescription> issued = new ArrayList<>();
    private CourseStatus status = CourseStatus.ACTIVE;
    private int durationDays;
    private boolean agreed;
    private LocalDate completionDate;
    private BigDecimal finalCost;

    // Starts the course with its first treatment and an initial estimate.
    public TreatmentCourse(String courseID, Patient patient, Practitioner practitioner,
                           int durationDays, TreatmentItem firstItem) {
        this.courseID = Person.required(courseID, "Course ID");
        this.patient = Objects.requireNonNull(patient);
        this.practitioner = Objects.requireNonNull(practitioner);
        changeDuration(durationDays);
        addItem(firstItem);
    }

    // Stops changes to cancelled or completed courses.
    private void checkActive() {
        if (status != CourseStatus.ACTIVE) {
            throw new IllegalStateException("The course is not active.");
        }
    }

    // Updates the number of days without changing the item fees.
    public void changeDuration(int days) {
        checkActive();
        if (days < 1) {
            throw new IllegalArgumentException("Enter at least one day.");
        }
        durationDays = days;
    }

    // Polymorphism: Each item works out its own cost.
    public void addItem(TreatmentItem item) {
        checkActive();
        Objects.requireNonNull(item);
        for (TreatmentItem existing : items) {
            if (existing.getItemID().equals(item.getItemID())) {
                throw new IllegalArgumentException("Item already added.");
            }
        }
        BigDecimal price = item.calculateCost();
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Invalid item cost.");
        }
        cost.setOriginalCost(cost.getOriginalCost().add(price));
        items.add(item);
        updateEstimate();
    }

    // Adds the report fee once the treatment item has been checked.
    public void addReport(ClinicalReport report) {
        checkActive();
        if (!items.contains(report.getItem()) || reports.contains(report)) {
            throw new IllegalArgumentException("Check the report and treatment item.");
        }
        reports.add(report);
        cost.addAdditionalCost(report.calculateCost());
        updateEstimate();
    }

    // Records the prescription against the treatment that led to it.
    public void addPrescription(TreatmentItem item, Prescription prescription) {
        checkActive();
        if (!items.contains(item) || prescription.getPatient() != patient
                || prescription.getStatus() != PrescriptionStatus.ACTIVE) {
            throw new IllegalArgumentException("Check the item, patient and prescription.");
        }
        for (Prescription existing : prescriptions.keySet()) {
            if (existing.getPrescriptionID().equals(prescription.getPrescriptionID())) {
                throw new IllegalArgumentException("Prescription already recorded.");
            }
        }
        prescriptions.put(prescription, item);
    }

    // Finds the treatment linked to a prescription.
    public TreatmentItem getTreatmentFor(Prescription prescription) {
        return prescriptions.get(prescription);
    }

    // Records the charge when the medicine is supplied.
    public void issueMedicine(Prescription prescription, LocalDate date) {
        checkActive();
        if (!prescriptions.containsKey(prescription) || issued.contains(prescription)
                || prescription.getStatus() != PrescriptionStatus.ACTIVE
                || date.isBefore(prescription.getPrescriptionDate())
                || date.isAfter(prescription.getExpiryDate())) {
            throw new IllegalStateException("Cannot issue this prescription.");
        }
        cost.addAdditionalCost(prescription.calculateCost());
        issued.add(prescription);
        updateEstimate();
    }

    // Records a referral once for this course.
    public void addReferral(Referral referral) {
        checkActive();
        for (Referral existing : referrals) {
            if (existing.getReferralID().equals(referral.getReferralID())) {
                throw new IllegalArgumentException("Referral already recorded.");
            }
        }
        referrals.add(Objects.requireNonNull(referral));
    }

    // Adds the fee charged by another hospital.
    public void addExternalCost(BigDecimal fee) {
        checkActive();
        cost.addAdditionalCost(fee);
        updateEstimate();
    }

    // Asks for agreement again if the amount changes.
    private void updateEstimate() {
        BigDecimal total = cost.calculateTotal();
        if (total.compareTo(cost.getEstimatedCost()) != 0) {
            agreed = false;
        }
        cost.setEstimatedCost(total);
    }

    // Returns the latest estimate for the patient.
    public BigDecimal estimateCost() {
        return cost.getEstimatedCost();
    }

    // Only the patient on this course can accept the estimate.
    public void agreeToCost(Patient client) {
        checkActive();
        if (client != patient) {
            throw new IllegalArgumentException("Wrong patient.");
        }
        agreed = true;
    }

    // Cancels the course but keeps its treatment history.
    public void cancel() {
        checkActive();
        status = CourseStatus.CANCELLED;
        agreed = false;
    }

    // Applies one restart fee when a cancelled course resumes.
    public void resume(BigDecimal fee) {
        if (status != CourseStatus.CANCELLED) {
            throw new IllegalStateException("Only cancelled courses can restart.");
        }
        if (fee == null || fee.signum() <= 0) {
            throw new IllegalArgumentException("A positive restart fee is required.");
        }
        cost.addExtraCharge(fee);
        updateEstimate();
        status = CourseStatus.ACTIVE;
    }

    // Saves the final cost and date once the patient has agreed.
    public void complete(LocalDate date) {
        checkActive();
        if (!agreed) {
            throw new IllegalStateException("The patient must agree to the cost.");
        }
        for (TreatmentItem item : items) {
            if (date.isBefore(item.getTreatmentDate())) {
                throw new IllegalArgumentException("Treatment is still pending.");
            }
        }
        completionDate = date;
        finalCost = cost.calculateTotal();
        status = CourseStatus.COMPLETED;
    }

    // Returns a read-only list of the treatments.
    public List<TreatmentItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    // Shows the current course status.
    public CourseStatus getStatus() {
        return status;
    }

    // Returns the planned duration in days.
    public int getDurationDays() {
        return durationDays;
    }

    // Returns the completion date once the course ends.
    public LocalDate getCompletionDate() {
        return completionDate;
    }

    // Returns the final cost once the course ends.
    public BigDecimal getFinalCost() {
        return finalCost;
    }

    // Returns the course ID.
    public String getCourseID() {
        return courseID;
    }

    // Returns the patient.
    public Patient getPatient() {
        return patient;
    }

    // Returns the practitioner.
    public Practitioner getPractitioner() {
        return practitioner;
    }
}