package com.lhm.lhmsystem.bridge;

import com.lhm.lhmsystem.model.*;
import java.math.BigDecimal;
import java.util.Objects;

// Inheritance: One payment covers all or part of a completed course.
public final class CoursePayment extends Payment {

    // Association: The course links each payment to the patient.
    private final TreatmentCourse course;
    private final PayerType payer;
    private final BigDecimal share;

    // Saves the amount owed by this payer.
    public CoursePayment(String id, PaymentProcessor processor,
                         TreatmentCourse course, PayerType payer, BigDecimal share) {
        super(id, processor);
        if (course.getStatus() != CourseStatus.COMPLETED || share.signum() <= 0) {
            throw new IllegalArgumentException("Check the course and payment amount.");
        }
        this.course = course;
        this.payer = Objects.requireNonNull(payer);
        this.share = checkFee(share);
    }

    // Polymorphism: Uses the agreed share instead of charging every item again.
    @Override
    public BigDecimal calculateAmount() {
        return share;
    }

    // Returns the course being paid for.
    public TreatmentCourse getCourse() {
        return course;
    }

    // Shows whether the patient or insurer paid.
    public PayerType getPayer() {
        return payer;
    }
}