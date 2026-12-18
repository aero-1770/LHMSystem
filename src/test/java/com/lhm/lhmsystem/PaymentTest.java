package com.lhm.lhmsystem;

import com.lhm.lhmsystem.model.*;
import com.lhm.lhmsystem.bridge.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PaymentTest {

    // Each test starts with fresh fictional records.
    private final LocalDate today = LocalDate.now();
    private final Patient patient = new Patient("P1", "Sam", "", "",
            LocalDate.of(2000, 1, 1), "Unspecified", new MedicalRecord("M1"));
    private final Practitioner doctor =
            new Practitioner("D1", "Alex", "", "", "General", "Doctor");

    private final Consultation first =
            new Consultation("I1", "Check-up", today, new BigDecimal("100.00"));
    private final TreatmentCourse course =
            new TreatmentCourse("TC1", patient, doctor, 1, first);

    private final InsuranceProvider provider = new InsuranceProvider("I1", "Sample", "000");
    private final InsurancePolicy policy = new InsurancePolicy("POL1", patient, provider,
            BigDecimal.TEN, new BigDecimal("80.00"), true);

    // Prepares a completed course with a GBP 100 bill.
    private CourseBill createBill() {
        patient.addPolicy(policy);
        course.agreeToCost(patient);
        course.complete(today);
        return new CourseBill(course);
    }

    // Checks the surcharge, remaining balance and cash change.
    @Test
    void insuranceThenCash() {
        CourseBill bill = createBill();
        bill.applyInsurance(policy);
        assertEquals(new BigDecimal("8.00"), bill.getSurcharge());
        assertEquals(new BigDecimal("28.00"), bill.getBalance());
        CashPaymentProcessor cash = new CashPaymentProcessor(new BigDecimal("30.00"));
        assertTrue(bill.payBalance(cash));
        assertEquals(new BigDecimal("2.00"), cash.calculateChange());
        assertEquals(new BigDecimal("0.00"), bill.getBalance());
    }

    // A second claim must leave the balance unchanged.
    @Test
    void insuranceOnlyOnce() {
        CourseBill bill = createBill();
        bill.applyInsurance(policy);
        assertThrows(IllegalStateException.class, () -> bill.applyInsurance(policy));
        assertEquals(new BigDecimal("28.00"), bill.getBalance());
    }

    // An inactive policy cannot reduce the bill.
    @Test
    void inactivePolicy() {
        CourseBill bill = createBill();
        policy.setActive(false);
        assertThrows(IllegalArgumentException.class, () -> bill.applyInsurance(policy));
        assertFalse(bill.hasUsedInsurance());
        assertEquals(new BigDecimal("100.00"), bill.getBalance());
    }

    // A declined card leaves the same amount due for another attempt.
    @Test
    void failedPaymentRetry() {
        CourseBill bill = createBill();
        bill.applyInsurance(policy);
        assertFalse(bill.payBalance(new CardPaymentProcessor("REF1", false)));
        assertEquals(new BigDecimal("28.00"), bill.getBalance());
        assertTrue(bill.payBalance(new CardPaymentProcessor("REF2", true)));
        assertThrows(IllegalStateException.class,
                () -> bill.payBalance(new CashPaymentProcessor(new BigDecimal("100"))));
    }

    // Bridge: Switching from cash to card keeps the same medicine price.
    @Test
    void switchProcessor() {
        Payment payment = new PharmaceuticalPayment("B1",
                new CashPaymentProcessor(BigDecimal.ONE), 2, BigDecimal.TEN);
        assertFalse(payment.processPayment());
        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        payment.setProcessor(new CardPaymentProcessor("REF3", true));
        assertTrue(payment.processPayment());
        assertEquals(new BigDecimal("20.00"), payment.getAmount());
        assertEquals(PaymentStatus.PAID, payment.getStatus());
        assertThrows(IllegalStateException.class, payment::processPayment);
    }

    // A course must be completed before billing.
    @Test
    void uncompletedBill() {
        assertThrows(IllegalStateException.class, () -> new CourseBill(course));
    }
}