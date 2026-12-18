package com.lhm.lhmsystem;

import com.lhm.lhmsystem.bridge.*;
import com.lhm.lhmsystem.model.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Keeps one balance for each completed course, including failed attempts.
public final class CourseBill {

    private final TreatmentCourse course;
    private final List<CoursePayment> attempts = new ArrayList<>();
    private BigDecimal balance;
    private BigDecimal surcharge = BigDecimal.ZERO;
    private boolean insuranceUsed;

    // Starts the bill at the final treatment cost.
    CourseBill(TreatmentCourse course) {
        if (course.getStatus() != CourseStatus.COMPLETED) {
            throw new IllegalStateException("Complete the course before payment.");
        }
        this.course = course;
        balance = course.getFinalCost();
    }

    // Bridge: The payment passes the amount to the selected processor.
    private boolean charge(PaymentProcessor processor, PayerType payer, BigDecimal amount) {
        String id = course.getCourseID() + "-P" + (attempts.size() + 1);
        CoursePayment payment = new CoursePayment(id, processor, course, payer, amount);
        attempts.add(payment);
        return payment.processPayment();
    }

    // Applies insurance once and leaves any shortfall and surcharge for the patient.
    public void applyInsurance(InsurancePolicy policy) {
        if (insuranceUsed || balance.signum() == 0) {
            throw new IllegalStateException("No further insurance claim is allowed.");
        }
        Patient patient = course.getPatient();
        if (!patient.getPolicies().contains(policy) || !policy.isActive()) {
            throw new IllegalArgumentException("Select an active policy for this patient.");
        }
        InsurancePaymentProcessor insurer = new InsurancePaymentProcessor(patient, policy);
        BigDecimal covered = insurer.calculateCoverage(balance);
        BigDecimal patientShare = insurer.calculatePatientShare(balance);
        if (covered.signum() <= 0 || !charge(insurer, PayerType.INSURER, covered)) {
            throw new IllegalStateException("No amount was covered.");
        }
        surcharge = patientShare.add(covered).subtract(balance);
        balance = patientShare;
        insuranceUsed = true;
    }

    // Leaves the balance unchanged if the cash or card payment fails.
    public boolean payBalance(PaymentProcessor processor) {
        if (!(processor instanceof CashPaymentProcessor || processor instanceof CardPaymentProcessor)) {
            throw new IllegalArgumentException("Choose cash or card for the patient.");
        }
        if (balance.signum() == 0) {
            throw new IllegalStateException("Nothing left to pay.");
        }
        if (!charge(processor, PayerType.CLIENT, balance)) {
            return false;
        }
        balance = BigDecimal.ZERO.setScale(2);
        return true;
    }

    // Returns the amount still owed.
    public BigDecimal getBalance() {
        return balance;
    }

    // Returns the extra charge from the insurer.
    public BigDecimal getSurcharge() {
        return surcharge;
    }

    // Returns a summary without exposing the payment objects for another charge.
    public List<String> getHistory() {
        List<String> history = new ArrayList<>();
        for (CoursePayment p : attempts) {
            history.add(p.getPaymentID() + " " + p.getPayer() + " "
                    + p.getAmount() + " " + p.getStatus());
        }
        return Collections.unmodifiableList(history);
    }

    // Checks whether insurance has already paid its share of this bill.
    public boolean hasUsedInsurance() {
        return insuranceUsed;
    }
}