package com.lhm.lhmsystem.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

// Association: Links the practitioner report to a treatment item.
public class ClinicalReport {

    // Encapsulation: Keeps these details private.
    private final TreatmentItem item;
    private final Practitioner practitioner;
    private final LocalDate reportDate;
    private final String details;
    private final BigDecimal fee;
    private final List<String> documents = new ArrayList<>();

    // Saves the findings and checks the report fee.
    public ClinicalReport(TreatmentItem item, Practitioner practitioner,
                          LocalDate reportDate, String details, BigDecimal fee) {
        this.item = Objects.requireNonNull(item);
        this.practitioner = Objects.requireNonNull(practitioner);
        this.reportDate = Objects.requireNonNull(reportDate);
        this.details = Person.required(details, "Report details");
        if (fee == null || fee.signum() < 0) {
            throw new IllegalArgumentException("Invalid report fee.");
        }
        this.fee = fee;
    }

    // Records the file name for later reference.
    public void attachDocument(String fileName) {
        documents.add(Person.required(fileName, "File name"));
    }

    // Shows the file names attached to the report.
    public List<String> getDocuments() {
        return Collections.unmodifiableList(documents);
    }

    // Returns the charge for preparing the report.
    public BigDecimal calculateCost() {
        return fee;
    }

    // Returns the item.
    public TreatmentItem getItem() {
        return item;
    }

    // Returns the practitioner.
    public Practitioner getPractitioner() {
        return practitioner;
    }

    // Returns the report date.
    public LocalDate getReportDate() {
        return reportDate;
    }

    // Returns the details.
    public String getDetails() {
        return details;
    }

    // Returns the fee.
    public BigDecimal getFee() {
        return fee;
    }
}