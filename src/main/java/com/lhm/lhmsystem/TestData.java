package com.lhm.lhmsystem;

import com.lhm.lhmsystem.bridge.CardPaymentProcessor;
import com.lhm.lhmsystem.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

// Creates fictional records so users can try the menus straight away.
public final class TestData {

    private final LocalDate today = LocalDate.now();
    private final SiteManager manager = new SiteManager("SM001", "Michael Brown", "07700 900005", "m.brown@example.com", "LHM Central Clinic");
    private final InsuranceProvider insurer =
            new InsuranceProvider("I1", "Oakfield Health Cover", "01632 960010");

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
        pins.put("PAT001", "1234");
        pins.put("PAT002", "2222");
        pins.put("DOC001", "2468");
        pins.put("DOC002", "1357");
        pins.put("ADM001", "5678");
        pins.put("SM001", "4321");

        staff.put("DOC001", new Practitioner("DOC001", "Dr James Anderson", "07700 900003", "j.anderson@example.com", "General Practice", "Doctor"));
        staff.put("DOC002", new Practitioner("DOC002", "Dr Emily Roberts", "07700 900004", "e.roberts@example.com", "Surgery", "Surgeon"));
        for (Practitioner practitioner : staff.values()) {
            system.addPractitioner(practitioner);
        }

        Patient sarah = new Patient("PAT001", "Sarah Ahmed", "07700 900001", "s.ahmed@example.com",
                LocalDate.of(2000, 1, 1), "Female", new MedicalRecord("MR-PAT001"));
        Patient daniel = new Patient("PAT002", "Daniel Wilson", "07700 900002", "d.wilson@example.com",
                LocalDate.of(1998, 5, 12), "Male", new MedicalRecord("MR-PAT002"));
        system.registerPatient(sarah);
        system.registerPatient(daniel);

        sarah.getMedicalRecord().addEntry("Previous consultation for seasonal allergies.");
        sarah.getMedicalRecord().addAllergy("Latex");
        daniel.getMedicalRecord().addEntry("Annual health check completed.");
        sarah.addPolicy(new InsurancePolicy("POL1", sarah, insurer,
                new BigDecimal("10"), new BigDecimal("80.00"), true));

        // Both patients book the same time, so each gets a different practitioner.
        LocalDate day = today.minusDays(2);
        Appointment first = system.requestAppointment(sarah, day.atTime(9, 0), "Online");
        Appointment second = system.requestAppointment(daniel, day.atTime(9, 0), "Walk-in");

        // TC1: Sarah can view a prescription and agree to the current estimate.
        Consultation review = new Consultation("SEED1", "Allergy consultation",
                day, new BigDecimal("50.00"));
        TreatmentCourse active = system.createTreatmentCourse(first, 5, review);
        visits.put(first, active);
        addPrescription(active, review, latest);

        // TC2: Dr Roberts can restart Daniel's cancelled course with a restart fee.
        TreatmentCourse cancelled = system.createTreatmentCourse(second, 3,
                new Consultation("SEED2", "Post-operative review", day, new BigDecimal("40.00")));
        visits.put(second, cancelled);
        cancelled.cancel();

        // TC3: Sarah can choose insurance, card or cash for an unpaid bill.
        Appointment third = system.requestAppointment(sarah, day.atTime(11, 0), "Walk-in");
        TreatmentCourse unpaid = system.createTreatmentCourse(third, 1,
                new Operation("SEED3", "Skin biopsy", day, "Outpatient procedure",
                        new BigDecimal("100.00")));
        visits.put(third, unpaid);
        unpaid.agreeToCost(sarah);
        system.completeTreatment(unpaid, day);
        system.getBill(unpaid);

        // TC4: Daniel can view an existing payment with no balance left.
        Appointment fourth = system.requestAppointment(daniel, day.atTime(11, 0), "Online");
        TreatmentCourse paid = system.createTreatmentCourse(fourth, 1,
                new Consultation("SEED4", "Routine health check", day, new BigDecimal("60.00")));
        visits.put(fourth, paid);
        paid.agreeToCost(daniel);
        system.completeTreatment(paid, today);
        system.getBill(paid).payBalance(new CardPaymentProcessor("SAMPLE-CARD-01", true));

        // Two confirmed appointments are waiting for their first treatment.
        visits.put(system.requestAppointment(sarah, today.atTime(10, 0), "Online"), null);
        visits.put(system.requestAppointment(daniel, today.atTime(10, 0), "Walk-in"), null);
    }

    // Links a fictional prescription to the visit and adds GBP 10 to the bill.
    private void addPrescription(TreatmentCourse course, TreatmentItem item,
                                 Map<TreatmentCourse, Prescription> latest) {
        Medicine sample = new Medicine("MED001", "Loratadine", "Tablet",
                new BigDecimal("5.00"), "Seasonal allergy relief");
        PrescriptionItem line = new PrescriptionItem(sample, "As prescribed",
                "See prescription label", 2, 1);
        Prescription rx = new Prescription("RX001", course.getPatient(),
                course.getPractitioner(), item.getTreatmentDate(), today.plusDays(30), 2, line);
        course.addPrescription(item, rx);
        course.issueMedicine(rx, item.getTreatmentDate());
        latest.put(course, rx);
    }
}