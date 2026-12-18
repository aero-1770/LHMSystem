package com.lhm.lhmsystem.bridge;

import java.math.BigDecimal;

// Inheritance: ConsultationPayment uses the payment steps in Payment.
public class ConsultationPayment extends Payment {

    private final String consultationType;
    private final BigDecimal consultationFee;
    private final BigDecimal followUpFee;

    // Saves the details used to work out this bill.
    public ConsultationPayment(String paymentID, PaymentProcessor processor,
            String consultationType,
            BigDecimal consultationFee,
            BigDecimal followUpFee) {
        super(paymentID, processor);
        this.consultationType = required(consultationType);
        if (!isFollowUp() && !"Initial".equalsIgnoreCase(this.consultationType)) {
            throw new IllegalArgumentException("Choose Initial or Follow-up.");
        }
        this.consultationFee = checkFee(consultationFee);
        this.followUpFee = checkFee(followUpFee);
    }

    // Recognises common ways of writing a follow-up visit.
    public boolean isFollowUp() {
        String type = consultationType.replace("-", "").replace(" ", "");
        return "followup".equalsIgnoreCase(type);
    }

    // Polymorphism: Uses the fee for the selected visit type.
    @Override
    public BigDecimal calculateAmount() {
        return isFollowUp() ? followUpFee : consultationFee;
    }

    // Returns the consultation type.
    public String getConsultationType() {
        return consultationType;
    }

    // Returns the consultation fee.
    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    // Returns the follow up fee.
    public BigDecimal getFollowUpFee() {
        return followUpFee;
    }
}