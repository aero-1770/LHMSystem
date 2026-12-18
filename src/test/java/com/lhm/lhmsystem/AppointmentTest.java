package com.lhm.lhmsystem;

import com.lhm.lhmsystem.model.*;
import com.lhm.lhmsystem.bridge.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AppointmentTest {

    // Each test starts with fresh fictional records.
    private final LocalDate today = LocalDate.now();
    private final Patient patient = new Patient("P1", "Sam", "", "",
            LocalDate.of(2000, 1, 1), "Unspecified", new MedicalRecord("M1"));
    private final Practitioner doctor =
            new Practitioner("D1", "Alex", "", "", "General", "Doctor");

    private final LocalDateTime slot = today.atTime(10, 0);
    private final Appointment visit = new Appointment("A1", slot, "Online", patient);

    // Checks that a confirmed visit keeps the correct patient and doctor.
    @Test
    void confirmAssignedVisit() {
        visit.setPractitioner(doctor);
        visit.confirm();
        assertTrue(visit.isConfirmed());
        assertSame(patient, visit.getPatient());
        assertSame(doctor, visit.getPractitioner());
    }

    // An appointment needs a practitioner before confirmation.
    @Test
    void missingPractitioner() {
        assertThrows(IllegalStateException.class, visit::confirm);
        assertEquals(Appointment.Status.PENDING, visit.getStatus());
    }

    // An unavailable practitioner cannot take a new visit.
    @Test
    void unavailablePractitioner() {
        doctor.setAvailable(false);
        assertThrows(IllegalArgumentException.class, () -> visit.setPractitioner(doctor));
    }

    // A cancelled appointment cannot be confirmed again.
    @Test
    void cancelledVisit() {
        visit.setPractitioner(doctor);
        visit.confirm();
        visit.cancel();
        assertEquals(Appointment.Status.CANCELLED, visit.getStatus());
        assertThrows(IllegalStateException.class, visit::confirm);
    }

    // The same patient cannot book the same time twice.
    @Test
    void duplicateBooking() {
        LHMSystem system = new LHMSystem();
        system.registerPatient(patient);
        system.addPractitioner(doctor);
        system.requestAppointment(patient, slot, "Online");
        assertThrows(IllegalStateException.class,
                () -> system.requestAppointment(patient, slot, "Walk-in"));
    }

    // Two patients cannot share the same medical record.
    @Test
    void recordOwnership() {
        assertThrows(IllegalStateException.class, () ->
                new Patient("P2", "Mia", "", "", today, "", patient.getMedicalRecord()));
    }
}