package com.lhm.lhmsystem;

import com.lhm.lhmsystem.bridge.CardPaymentProcessor;
import com.lhm.lhmsystem.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

// Creates fictional records so users can try the menus straight away.
public final class TestData {

    private final LocalDate today = LocalDate.now();
    private final SiteManager manager = new SiteManager("S1", "Taylor", "", "", "LHM");
    private final InsuranceProvider insurer =
            new InsuranceProvider("I1", "Sample Cover", "000");

    // Returns the manager used by the site manager and admin menus.
    public SiteManager getManager() {
        return manager;
    }

    // Uses the same provider for sample policies and new policies.
    public InsuranceProvider getInsurer() {
        return insurer;
    }

    // Adds the sample accounts, appointments and courses once at startup.
    public void load(LHMSystem system, Map<String, String> pins,
                     Map<String, Practitioner> staff,
                     Map<Appointment, TreatmentCourse> visits,
                     Map<TreatmentCourse, Prescription> latest) {
        pins.put("P1", "1234");
        pins.put("P2", "2222");
        pins.put("D1", "2468");
        pins.put("D2", "1357");
        pins.put("A1", "5678");
        pins.put("S1", "4321");

        staff.put("D1", new Practitioner("D1", "Alex", "", "", "General", "Doctor"));
        staff.put("D2", new Practitioner("D2", "Jo", "", "", "Surgery", "Surgeon"));
        for (Practitioner practitioner : staff.values()) {
            system.addPractitioner(practitioner);
        }

        Patient sam = new Patient("P1", "Sam", "00001", "sam@example.com",
                LocalDate.of(2000, 1, 1), "Unspecified", new MedicalRecord("M1"));
        Patient mia = new Patient("P2", "Mia", "00002", "mia@example.com",
                LocalDate.of(1998, 5, 12), "Female", new MedicalRecord("M2"));
        system.registerPatient(sam);
        system.registerPatient(mia);

        sam.getMedicalRecord().addEntry("Previous consultation recorded.");
        sam.getMedicalRecord().addAllergy("Latex");
        mia.getMedicalRecord().addEntry("Previous check-up recorded.");
        sam.addPolicy(new InsurancePolicy("POL1", sam, insurer,
                new BigDecimal("10"), new BigDecimal("80.00"), true));

        // Both patients book the same time, so each gets a different practitioner.
        LocalDate day = today.minusDays(2);
        Appointment first = system.requestAppointment(sam, day.atTime(9, 0), "Online");
        Appointment second = system.requestAppointment(mia, day.atTime(9, 0), "Walk-in");

        // TC1: Sam can view a prescription and agree to the current estimate.
        Consultation review = new Consultation("SEED1", "Initial consultation",
                day, new BigDecimal("50.00"));
        TreatmentCourse active = system.createTreatmentCourse(first, 5, review);
        visits.put(first, active);
        addPrescription(active, review, latest);

        // TC2: Jo can restart Mia's cancelled course with a restart fee.
        TreatmentCourse cancelled = system.createTreatmentCourse(second, 3,
                new Consultation("SEED2", "Follow-up", day, new BigDecimal("40.00")));
        visits.put(second, cancelled);
        cancelled.cancel();

        // TC3: Sam can choose insurance, card or cash for an unpaid bill.
        Appointment third = system.requestAppointment(sam, day.atTime(11, 0), "Walk-in");
        TreatmentCourse unpaid = system.createTreatmentCourse(third, 1,
                new Operation("SEED3", "Minor procedure", day, "Sample procedure",
                        new BigDecimal("100.00")));
        visits.put(third, unpaid);
        unpaid.agreeToCost(sam);
        system.completeTreatment(unpaid, day);
        system.getBill(unpaid);

        // TC4: Mia can view an existing payment with no balance left.
        Appointment fourth = system.requestAppointment(mia, day.atTime(11, 0), "Online");
        TreatmentCourse paid = system.createTreatmentCourse(fourth, 1,
                new Consultation("SEED4", "Check-up", day, new BigDecimal("60.00")));
        visits.put(fourth, paid);
        paid.agreeToCost(mia);
        system.completeTreatment(paid, today);
        system.getBill(paid).payBalance(new CardPaymentProcessor("SAMPLE-CARD-01", true));

        // Two confirmed appointments are waiting for their first treatment.
        visits.put(system.requestAppointment(sam, today.atTime(10, 0), "Online"), null);
        visits.put(system.requestAppointment(mia, today.atTime(10, 0), "Walk-in"), null);
    }

    // Links a fictional prescription to the visit and adds GBP 10 to the bill.
    private void addPrescription(TreatmentCourse course, TreatmentItem item,
                                 Map<TreatmentCourse, Prescription> latest) {
        Medicine sample = new Medicine("MED-SAMPLE", "Sample A", "Tablet",
                new BigDecimal("5.00"), "Fictional item for the console");
        PrescriptionItem line = new PrescriptionItem(sample, "Sample dose",
                "Sample frequency", 2, 1);
        Prescription rx = new Prescription("RX-SAMPLE", course.getPatient(),
                course.getPractitioner(), item.getTreatmentDate(), today.plusDays(30), 2, line);
        course.addPrescription(item, rx);
        course.issueMedicine(rx, item.getTreatmentDate());
        latest.put(course, rx);
    }
}