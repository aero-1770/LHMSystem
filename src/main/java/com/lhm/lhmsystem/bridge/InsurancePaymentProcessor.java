package com.lhm.lhmsystem.bridge;

import java.math.BigDecimal;
import java.util.Objects;
import com.lhm.lhmsystem.model.InsurancePolicy;
import com.lhm.lhmsystem.model.Patient;

// Association: Checks one patient's policy for a single claim.
public class InsurancePaymentProcessor implements PaymentProcessor {

    private final InsurancePolicy policy;
    private final Patient patient;
    private boolean processed;

    // Links the claim to the patient and the selected policy.
    public InsurancePaymentProcessor(Patient patient, InsurancePolicy policy) {
        this.patient = Objects.requireNonNull(patient);
        this.policy = Objects.requireNonNull(policy);
    }

    // Checks that this active policy belongs to the patient.
    public boolean verifyCoverage() {
        return policy.isActive() && policy.getPatient() == patient;
    }

    // Returns the smaller of the bill and the coverage limit.
    public BigDecimal calculateCoverage(BigDecimal amount) {
        BigDecimal bill = Payment.checkFee(amount);
        return verifyCoverage() ? bill.min(policy.getAmountCovered()) : BigDecimal.ZERO;
    }

    // Shows the part the patient owes, including the policy surcharge.
    public BigDecimal calculatePatientShare(BigDecimal amount) {
        BigDecimal covered = calculateCoverage(amount);
        if (!verifyCoverage()) {
            return amount;
        }
        return amount.subtract(covered).add(policy.calculateSurcharge(covered));
    }

    // Polymorphism: Only accepts the insurer's covered portion as a payment.
    @Override
    public boolean pay(BigDecimal amount) {
        if (processed || amount == null || amount.signum() <= 0
                || calculateCoverage(amount).compareTo(amount) != 0) {
            return false;
        }
        processed = true;
        return true;
    }
}