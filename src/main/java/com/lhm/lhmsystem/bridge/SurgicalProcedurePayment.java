package com.lhm.lhmsystem.bridge;

import java.math.BigDecimal;

// Inheritance: SurgicalProcedurePayment uses the payment steps in Payment.
public class SurgicalProcedurePayment extends Payment {

    private final String procedureType;
    private final BigDecimal procedureFee;
    private final BigDecimal equipmentFee;
    private final BigDecimal theatreFee;

    // Saves the details used to work out this bill.
    public SurgicalProcedurePayment(String paymentID, PaymentProcessor processor,
            String procedureType,
            BigDecimal procedureFee,
            BigDecimal equipmentFee,
            BigDecimal theatreFee) {
        super(paymentID, processor);
        this.procedureType = required(procedureType);
        this.procedureFee = checkFee(procedureFee);
        this.equipmentFee = checkFee(equipmentFee);
        this.theatreFee = checkFee(theatreFee);
    }

    // Polymorphism: Adds the procedure, equipment and theatre fees.
    @Override
    public BigDecimal calculateAmount() {
        return procedureFee.add(equipmentFee).add(theatreFee);
    }

    // Returns the procedure type.
    public String getProcedureType() {
        return procedureType;
    }

    // Returns the procedure fee.
    public BigDecimal getProcedureFee() {
        return procedureFee;
    }

    // Returns the equipment fee.
    public BigDecimal getEquipmentFee() {
        return equipmentFee;
    }

    // Returns the theatre fee.
    public BigDecimal getTheatreFee() {
        return theatreFee;
    }
}