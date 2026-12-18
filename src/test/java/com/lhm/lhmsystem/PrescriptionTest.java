package com.lhm.lhmsystem;

import com.lhm.lhmsystem.model.*;
import com.lhm.lhmsystem.bridge.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrescriptionTest {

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

    private final Medicine medicine = new Medicine("M1", "Sample A", "Tablet",
            new BigDecimal("5.00"), "Fictional item");
    private final PrescriptionItem line =
            new PrescriptionItem(medicine, "Sample", "Sample", 2, 1);
    private final Prescription rx =
            new Prescription("RX1", patient, doctor, today, today.plusDays(5), 1, line);

    // Two units at five pounds add ten pounds only once.
    @Test
    void issueOnce() {
        course.addPrescription(first, rx);
        assertSame(first, course.getTreatmentFor(rx));
        course.issueMedicine(rx, today);
        assertThrows(IllegalStateException.class, () -> course.issueMedicine(rx, today));
        assertEquals(new BigDecimal("110.00"), course.estimateCost());
    }

    // The last repeat can be issued on the expiry date.
    @Test
    void lastAllowedRepeat() {
        Prescription copy = rx.repeatPrescription("RX2", rx.getExpiryDate());
        assertEquals("RX2", copy.getPrescriptionID());
        assertEquals(0, rx.getRemainingRepeats());
        assertThrows(IllegalStateException.class, () -> rx.repeatPrescription("RX3", today));
    }

    // An expired prescription keeps its unused repeat.
    @Test
    void expired() {
        assertThrows(IllegalStateException.class,
                () -> rx.repeatPrescription("RX2", rx.getExpiryDate().plusDays(1)));
        assertEquals(1, rx.getRemainingRepeats());
    }

    // Suspension blocks repeat requests.
    @Test
    void suspended() {
        rx.suspend();
        assertThrows(IllegalStateException.class, () -> rx.repeatPrescription("RX2", today));
    }

    // Cancellation blocks repeat requests.
    @Test
    void cancelled() {
        rx.cancel();
        assertThrows(IllegalStateException.class, () -> rx.repeatPrescription("RX2", today));
    }
}