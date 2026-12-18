package com.lhm.lhmsystem;

import com.lhm.lhmsystem.model.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

// Coordinates appointments, treatment courses and their bills.
public class LHMSystem {

    // Encapsulation: Each system keeps its own records during the session.
    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private final List<Practitioner> practitioners = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final Map<Appointment, TreatmentCourse> courses = new LinkedHashMap<>();
    private final Map<TreatmentCourse, CourseBill> bills = new HashMap<>();
    private int messageNumber;

    // Starts the console without a separate demo class.
    public static void main(String[] args) {
        new TreatmentConsole(new LHMSystem()).run();
    }

    // Rejects duplicate patient IDs before saving the patient.
    public void registerPatient(Patient patient) {
        if (patients.putIfAbsent(patient.getPersonID(), patient) != null) {
            throw new IllegalArgumentException("Patient ID already exists.");
        }
    }

    // Finds the same patient when they come back for treatment.
    public Patient findPatient(String id) {
        Patient patient = patients.get(id);
        if (patient == null) {
            throw new IllegalArgumentException("Unknown patient ID.");
        }
        return patient;
    }

    // Keeps each practitioner on the staff list once.
    public void addPractitioner(Practitioner doctor) {
        for (Practitioner other : practitioners) {
            if (other.getPersonID().equals(doctor.getPersonID())) {
                throw new IllegalArgumentException("Practitioner ID already exists.");
            }
        }
        practitioners.add(doctor);
    }

    // Checks registration and prevents a second booking at the same time.
    public Appointment requestAppointment(Patient patient, LocalDateTime time, String type) {
        if (findPatient(patient.getPersonID()) != patient
                || !("Online".equalsIgnoreCase(type) || "Walk-in".equalsIgnoreCase(type))) {
            throw new IllegalArgumentException("Check the patient and appointment type.");
        }
        Appointment visit = new Appointment("A" + (appointments.size() + 1), time, type, patient);
        allocatePractitioner(visit);
        visit.confirm();
        appointments.add(visit);
        sendNotification(patient, "Appointment " + visit.getAppointmentID()
                + " confirmed with " + visit.getPractitioner().getName());
        return visit;
    }

    // Finds the first available practitioner without a booking at that time.
    private void allocatePractitioner(Appointment visit) {
        for (Practitioner doctor : practitioners) {
            boolean busy = !doctor.isAvailable();
            for (Appointment other : appointments) {
                if (other.isConfirmed() && other.getAppointmentTime().equals(visit.getAppointmentTime())) {
                    if (other.getPatient() == visit.getPatient()) {
                        throw new IllegalStateException("Patient already booked at this time.");
                    }
                    if (other.getPractitioner() == doctor) {
                        busy = true;
                    }
                }
            }
            if (!busy) {
                visit.setPractitioner(doctor);
                return;
            }
        }
        throw new IllegalStateException("No practitioner available at this time.");
    }

    // Association: Each confirmed appointment starts at most one course.
    public TreatmentCourse createTreatmentCourse(Appointment visit, int days, TreatmentItem first) {
        if (!appointments.contains(visit) || !visit.isConfirmed() || courses.containsKey(visit)) {
            throw new IllegalStateException("Choose an unused confirmed appointment.");
        }
        TreatmentCourse course = new TreatmentCourse("TC" + (courses.size() + 1),
                visit.getPatient(), visit.getPractitioner(), days, first);
        courses.put(visit, course);
        sendNotification(visit.getPractitioner(), "Course " + course.getCourseID() + " started.");
        return course;
    }

    // Gives the site manager a read-only copy of the course list.
    public List<TreatmentCourse> getCourses() {
        return Collections.unmodifiableList(new ArrayList<>(courses.values()));
    }

    // Saves the final cost, completion date and treatment history.
    public void completeTreatment(TreatmentCourse course, LocalDate date) {
        if (!courses.containsValue(course)) {
            throw new IllegalArgumentException("Course not found.");
        }
        course.complete(date);
        MedicalRecord record = course.getPatient().getMedicalRecord();
        for (TreatmentItem item : course.getItems()) {
            record.addEntry(item.getTreatmentDate() + " " + item.getDescription());
        }
        sendNotification(course.getPatient(), "Course completed. Final cost = " + course.getFinalCost());
    }

    // Reuses the same bill so returning to a course cannot reset its balance.
    public CourseBill getBill(TreatmentCourse course) {
        if (!courses.containsValue(course)) {
            throw new IllegalArgumentException("Course not found.");
        }
        return bills.computeIfAbsent(course, CourseBill::new);
    }

    private boolean loadingSamples;

    // Keeps sample notifications off the screen until the user logs in.
    void loadSampleData(Runnable load) {
        loadingSamples = true;
        try {
            load.run();
        } finally {
            loadingSamples = false;
        }
    }

    // Polymorphism: Patients and practitioners both receive messages as a Person.
    public void sendNotification(Person recipient, String message) {
        if (loadingSamples) {
            return;
        }
        new Notification("N" + (++messageNumber), recipient, message).send();
    }
}