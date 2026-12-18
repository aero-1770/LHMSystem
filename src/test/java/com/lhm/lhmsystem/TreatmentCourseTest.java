package com.lhm.lhmsystem;

import com.lhm.lhmsystem.model.*;
import com.lhm.lhmsystem.bridge.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TreatmentCourseTest {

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

    // One day is allowed, while zero days are rejected.
    @Test
    void oneDayMinimum() {
        assertEquals(1, course.getDurationDays());
        assertThrows(IllegalArgumentException.class, () -> course.changeDuration(0));
        assertEquals(1, course.getDurationDays());
    }

    // A course cannot start without a treatment item.
    @Test
    void requiresFirstItem() {
        assertThrows(NullPointerException.class,
                () -> new TreatmentCourse("TC2", patient, doctor, 1, null));
    }

    // The same item cannot be charged twice.
    @Test
    void duplicateItem() {
        assertThrows(IllegalArgumentException.class, () -> course.addItem(first));
        assertEquals(1, course.getItems().size());
    }

    // Rejects negative treatment costs.
    @Test
    void negativeFee() {
        assertThrows(IllegalArgumentException.class,
                () -> new Consultation("I2", "Follow-up", today, new BigDecimal("-0.01")));
    }

    // Checks that the patient agrees before completion.
    @Test
    void agreementRequired() {
        assertThrows(IllegalStateException.class, () -> course.complete(today));
        assertNull(course.getCompletionDate());
    }

    // Adding a new charge requires another agreement.
    @Test
    void newEstimateNeedsAgreement() {
        course.agreeToCost(patient);
        course.addItem(new Operation("I2", "Surgery", today, "Example", BigDecimal.TEN));
        assertEquals(new BigDecimal("110.00"), course.estimateCost());
        assertThrows(IllegalStateException.class, () -> course.complete(today));
    }

    // Checks the restart fee is positive and only added once.
    @Test
    void restartFee() {
        course.cancel();
        assertThrows(IllegalArgumentException.class, () -> course.resume(BigDecimal.ZERO));
        assertEquals(CourseStatus.CANCELLED, course.getStatus());
        course.resume(new BigDecimal("25.00"));
        assertEquals(CourseStatus.ACTIVE, course.getStatus());
        assertThrows(IllegalStateException.class, () -> course.resume(BigDecimal.TEN));
        assertEquals(new BigDecimal("125.00"), course.estimateCost());
    }

    // Checks the final cost and date, then blocks further changes.
    @Test
    void completionDateAndCost() {
        course.agreeToCost(patient);
        assertThrows(IllegalArgumentException.class, () -> course.complete(today.minusDays(1)));
        course.complete(today);
        assertEquals(CourseStatus.COMPLETED, course.getStatus());
        assertEquals(today, course.getCompletionDate());
        assertEquals(new BigDecimal("100.00"), course.getFinalCost());
        assertThrows(IllegalStateException.class, course::cancel);
    }
}