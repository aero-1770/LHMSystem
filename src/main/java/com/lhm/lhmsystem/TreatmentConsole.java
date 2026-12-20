package com.lhm.lhmsystem;

import com.lhm.lhmsystem.model.*;
import com.lhm.lhmsystem.bridge.*;
import java.math.BigDecimal;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

// Keeps keyboard input separate from the treatment rules.
public class TreatmentConsole {

    private final Scanner input = new Scanner(System.in);
    private final LHMSystem system;
    private final SiteManager manager;
    private final InsuranceProvider insurer;
    private final Map<TreatmentCourse, Prescription> latest = new HashMap<>();
    private TreatmentCourse current;
    private int sequence;

    // Loads the sample accounts and records before showing the login menu.
    public TreatmentConsole(LHMSystem system) {
        this.system = system;
        TestData data = new TestData();
        manager = data.getManager();
        insurer = data.getInsurer();
        system.loadSampleData(() -> data.load(system, pins, staff, visits, latest));
    }

    // Reads one answer and handles the end of console input.
    private String ask(String question) {
        System.out.print(question + " > ");
        String line = System.console() == null ? input.nextLine() : System.console().readLine();
        if (line == null) throw new NoSuchElementException();
        String answer = line.trim();
        if (answer.isEmpty()) {
            throw new IllegalArgumentException("Please enter a value.");
        }
        return answer;
    }

    // Reads a non-negative amount in pounds and pence.
    private BigDecimal money(String label) {
        BigDecimal amount = new BigDecimal(ask(label));
        if (amount.signum() < 0 || amount.scale() > 2 || amount.scale() < 0) {
            throw new IllegalArgumentException("Use a positive amount or zero, e.g. 50.00.");
        }
        return amount.setScale(2);
    }

    // Reads a positive number of days or units.
    private int count(String label) {
        int value = Integer.parseInt(ask(label));
        if (value < 1) {
            throw new IllegalArgumentException("Enter at least 1.");
        }
        return value;
    }

    // Keeps account details and appointments for this session only.
    private final Map<String, String> pins = new HashMap<>();
    private final Map<Appointment, TreatmentCourse> visits = new LinkedHashMap<>();
    private Patient account;
    private Practitioner clinician;
    private final Map<String, Practitioner> staff = new LinkedHashMap<>();

    // Shows only options that are available before opening an account.
    public void run() {
        System.out.println("========================================");
        System.out.println("    LHM TREATMENT MANAGEMENT SYSTEM");
        System.out.println("========================================");
        System.out.println("Welcome to LHM");
        try {
            while (true) {
                System.out.println("\nMAIN MENU\n1. Register Patient\n2. Login\n0. Exit");
                String choice = ask("Please select an option");
                if (choice.equals("0")) return;
                attempt(() -> {
                    switch (choice) {
                        case "1": register(); break;
                        case "2": login(); break;
                        default: System.out.println("Choose a listed option.");
                    }
                });
            }
        } catch (NoSuchElementException end) {
            System.out.println("Session closed.");
        }
    }

    // Keeps the user on the same menu after an invalid entry.
    private void attempt(Runnable action) {
        try {
            action.run();
        } catch (NumberFormatException | java.time.DateTimeException error) {
            System.out.println("Check the number or date format.");
        } catch (IllegalArgumentException | IllegalStateException error) {
            System.out.println(error.getMessage());
        }
    }

    // Generates the next available ID without changing existing accounts.
    private int nextNumber = 1;

    private String nextPatientID() {
        String id;
        do {
            id = String.format(Locale.ROOT, "PAT%03d", nextNumber++);
        } while (pins.containsKey(id) || passwords.containsKey(id));
        return id;
    }

    // Collects personal details before showing the patient's new ID.
    private void register() {
        System.out.println("\nPATIENT REGISTRATION");
        String name = ask("Full name");
        String phone = ask("Phone number");
        String email = ask("Email");
        LocalDate birth = LocalDate.parse(ask("Date of birth (YYYY-MM-DD)"));
        String gender = ask("Gender");

        String id = nextPatientID();
        System.out.println("\nYour Patient ID is " + id);
        Password password = createPassword();
        Patient patient = new Patient(id, name, phone, email, birth, gender,
                new MedicalRecord("MR-" + id));
        system.registerPatient(patient);
        passwords.put(id, password);
        System.out.println("Registration successful!");
        System.out.println("Please log in using your Patient ID and password.");
    }

    // Keeps the same ID and personal details if the passwords do not match.
    private Password createPassword() {
        while (true) {
            String first = readSecret("Create password");
            if (first.isBlank()) {
                System.out.println("Please enter a password.");
            } else if (first.equals(readSecret("Confirm password"))) {
                return new Password(first);
            } else {
                System.out.println("Passwords do not match. Please try again.");
            }
        }
    }

    // Hides typed passwords when a terminal supports it.
    private String readSecret(String prompt) {
        java.io.Console terminal = System.console();
        if (terminal == null) {
            System.out.print(prompt + " > ");
            return input.nextLine();
        }
        char[] value = terminal.readPassword("%s > ", prompt);
        if (value == null) throw new NoSuchElementException();
        try {
            return new String(value);
        } finally {
            Arrays.fill(value, ' ');
        }
    }

    // Encapsulation: New accounts keep a private password hash for this session.
    private final Map<String, Password> passwords = new HashMap<>();

    private static final class Password {
        private final byte[] salt = new byte[16];
        private final byte[] hash;

        private Password(String value) {
            new SecureRandom().nextBytes(salt);
            hash = derive(value);
        }

        private boolean matches(String value) {
            return MessageDigest.isEqual(hash, derive(value));
        }

        // Uses a different salt for each account.
        private byte[] derive(String value) {
            PBEKeySpec spec = new PBEKeySpec(value.toCharArray(), salt, 600_000, 256);
            try {
                return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec).getEncoded();
            } catch (GeneralSecurityException error) {
                throw new IllegalStateException("Password processing failed.", error);
            } finally {
                spec.clearPassword();
            }
        }
    }

    // Checks a registered patient's password or a sample account's PIN.
    private void login() {
        String id = ask("User ID").toUpperCase(Locale.ROOT);
        String secret = readSecret("Password or PIN");
        Password saved = passwords.get(id);
        boolean valid = saved == null ? secret.equals(pins.get(id)) : saved.matches(secret);
        if (!valid) {
            System.out.println(saved == null ? "Incorrect user ID or PIN." : "Incorrect user ID or password.");
            return;
        }

        // The saved ID decides which menu the user can access.
        if (staff.containsKey(id)) {
            practitionerMenu(id);
        } else if (manager.getPersonID().equals(id)) {
            managerList();
        } else if ("ADM001".equals(id)) {
            adminMenu();
        } else {
            patientMenu(id);
        }
    }

    // Opens this patient's account and clears the selection on sign out.
    private void patientMenu(String id) {
        account = system.findPatient(id);
        try {
            while (true) {
                System.out.println("\nPATIENT | " + account.getName() + " | " + id);
                System.out.println("1. Book appointment\n2. My appointments\n3. My courses");
                System.out.println("4. Medical record\n5. Insurance policies\n0. Sign out");
                String choice = ask("Please select an option");
                if (choice.equals("0")) return;
                attempt(() -> {
                    switch (choice) {
                        case "1": book(); break;
                        case "2": appointments(); break;
                        case "3": myCourses(); break;
                        case "4": account.getMedicalRecord().printRecord(); break;
                        case "5": showPolicies(account); break;
                        default: System.out.println("Choose a listed option.");
                    }
                });
            }
        } finally {
            current = null;
            account = null;
        }
    }

    // Confirms the appointment before asking for treatment details.
    private void book() {
        String type = ask("1 Walk-in, 2 Online, 0 Back");
        if (type.equals("0")) return;
        if (type.equals("1")) type = "Walk-in";
        if (type.equals("2")) type = "Online";
        Appointment visit = system.requestAppointment(account, LocalDateTime.now(), type);
        visits.put(visit, null);
        System.out.println("Your assigned practitioner will start the course after reviewing your record.");
    }

    // Lists only this patient's appointments, including any linked course.
    private void appointments() {
        List<Appointment> mine = new ArrayList<>();
        for (Appointment visit : visits.keySet()) {
            if (visit.getPatient() != account) continue;
            mine.add(visit);
            TreatmentCourse course = visits.get(visit);
            System.out.println(mine.size() + "  " + visit.getAppointmentID() + " | "
                    + visit.getAppointmentType() + " | " + visit.getAppointmentTime().withNano(0)
                    + " | " + visit.getPractitioner().getName() + " | " + visit.getStatus()
                    + (course == null ? "" : " | " + course.getCourseID()));
        }
        if (mine.isEmpty()) {
            System.out.println("No appointments yet. Book an appointment first.");
            return;
        }
        int n = Integer.parseInt(ask("Appointment number or 0 to go back"));
        if (n == 0) return;
        if (n < 1 || n > mine.size()) throw new IllegalArgumentException("Choose a listed appointment.");
        Appointment visit = mine.get(n - 1);
        if (visits.get(visit) != null) {
            System.out.println("Open My Courses to manage " + visits.get(visit).getCourseID());
            return;
        }
        if (!visit.isConfirmed()) return;
        if (confirm("Cancel appointment " + visit.getAppointmentID())) {
            visit.cancel();
            System.out.println("Appointment cancelled.");
        }
    }

    // Only an explicit yes confirms a cancellation.
    private boolean confirm(String question) {
        String answer = ask(question + "? Y/N");
        return answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("Yes");
    }


    // Association: Only the patient or assigned practitioner can open the course.
    private boolean canOpen(TreatmentCourse course) {
        return (account != null && course.getPatient() == account)
                || (clinician != null && course.getPractitioner() == clinician);
    }

    // Filters the list before asking for a course number.
    private void myCourses() {
        List<TreatmentCourse> mine = new ArrayList<>();
        for (TreatmentCourse course : system.getCourses()) {
            if (!canOpen(course)) continue;
            mine.add(course);
            String name = clinician == null ? "" : course.getPatient().getName() + " | ";
            System.out.println(mine.size() + "  " + name + summary(course));
        }
        if (mine.isEmpty()) {
            System.out.println("No courses yet. The assigned practitioner starts the course.");
            return;
        }
        int n = Integer.parseInt(ask("Course number or 0 to go back"));
        if (n == 0) return;
        if (n < 1 || n > mine.size()) throw new IllegalArgumentException("Choose a listed course.");
        current = mine.get(n - 1);
        try {
            courseMenu();
        } finally {
            current = null;
        }
    }

    // Displays enough information to tell two courses apart.
    private String summary(TreatmentCourse course) {
        return course.getCourseID() + " | " + course.getItems().get(0).getDescription()
                + " | " + course.getPractitioner().getName() + " | " + course.getStatus()
                + " | " + course.getDurationDays() + (course.getDurationDays() == 1 ? " day | GBP " : " days | GBP ") + course.estimateCost();
    }


    // Keeps patient decisions separate from clinical work.
    private void courseMenu() {
        while (canOpen(current)) {
            System.out.println("\nCOURSE | " + current.getPatient().getName() + " | " + summary(current));
            for (TreatmentItem item : current.getItems()) {
                System.out.println("  " + item.getTreatmentDate() + "  " + item.getDescription()
                        + "  GBP " + item.calculateCost());
            }
            if (current.getStatus() == CourseStatus.ACTIVE) {
                if (account != null) {
                    System.out.println("1 Agree to cost   2 Cancel course   3 View latest prescription");
                } else {
                    System.out.println("1 Add treatment   2 Change duration   3 Prescription");
                    System.out.println("4 Clinical report   5 Referral   6 Medical record");
                    System.out.println("7 Complete course   8 Cancel course");
                }
            } else if (current.getStatus() == CourseStatus.CANCELLED) {
                System.out.println(account == null ? "1 Restart course" :
                        "Contact your practitioner to restart this course.");
            } else {
                System.out.println("Completed on " + current.getCompletionDate());
                if (account != null) System.out.println("1 View bill / pay   3 View latest prescription");
            }
            String option = ask("Option or 0 to go back");
            if ("0".equals(option)) return;
            attempt(() -> {
                if (account != null) patientAction(option);
                else practitionerAction(option);
            });
        }
    }

    // Allows patients to agree, cancel, read a prescription or pay their own bill.
    private void patientAction(String option) {
        if (account == null || current.getPatient() != account) {
            throw new IllegalStateException("Open your own course.");
        }
        if ("3".equals(option) && current.getStatus() != CourseStatus.CANCELLED) {
            Prescription rx = latest.get(current);
            if (rx == null) {
                System.out.println("No prescription recorded.");
                return;
            }
            System.out.println(rx.getPrescriptionID() + " | " + rx.getStatus()
                    + " | Expiry " + rx.getExpiryDate());
            for (PrescriptionItem item : rx.getItems()) {
                System.out.println(item.getMedicine().getName() + " | " + item.getDosageInstructions());
            }
        } else if ("1".equals(option) && current.getStatus() == CourseStatus.COMPLETED) {
            pay();
        } else if ("1".equals(option) && current.getStatus() == CourseStatus.ACTIVE) {
            current.agreeToCost(account);
            System.out.println("Agreed to GBP " + current.estimateCost());
        } else if ("2".equals(option) && current.getStatus() == CourseStatus.ACTIVE) {
            cancelCourse();
        } else {
            System.out.println("Choose a listed option.");
        }
    }

    // Requests confirmation before cancelling the selected course.
    private void cancelCourse() {
        if (confirm("Cancel course " + current.getCourseID() + " for " + current.getPatient().getName())) {
            current.cancel();
            System.out.println("Course cancelled. A fee applies if you restart it.");
        } else {
            System.out.println("Course kept active.");
        }
    }

    // Opens the assigned practitioner's menu and clears it on sign out.
    private void practitionerMenu(String id) {
        clinician = staff.get(id);
        try {
            while (true) {
                System.out.println("\nPRACTITIONER | " + clinician.getName());
                System.out.println("1. Assigned appointments\n2. My courses\n0. Sign out");
                String action = ask("Please select an option");
                if (action.equals("0")) return;
                if (action.equals("1")) attempt(this::assignedVisits);
                else if (action.equals("2")) attempt(this::myCourses);
                else System.out.println("Choose a listed option.");
            }
        } finally {
            current = null;
            clinician = null;
        }
    }

    // Only confirmed appointments assigned to this practitioner can start a course.
    private void assignedVisits() {
        List<Appointment> pending = new ArrayList<>();
        for (Appointment visit : visits.keySet()) {
            if (!visit.isConfirmed() || visit.getPractitioner() != clinician
                    || visits.get(visit) != null) continue;
            pending.add(visit);
            System.out.println(pending.size() + "  " + visit.getAppointmentID() + " | "
                    + visit.getPatient().getName() + " | " + visit.getPatient().getPersonID());
        }
        if (pending.isEmpty()) {
            System.out.println("No appointments waiting for treatment.");
            return;
        }
        int n = Integer.parseInt(ask("Appointment number or 0 to go back"));
        if (n == 0) return;
        if (n < 1 || n > pending.size()) throw new IllegalArgumentException("Invalid appointment.");
        Appointment visit = pending.get(n - 1);
        visit.getPatient().getMedicalRecord().printRecord();
        String action = ask("1 Start course, 2 Update record, 0 Back");
        if ("2".equals(action)) {
            updateRecord(visit.getPatient());
        } else if ("1".equals(action)) {
            int days = count("Planned days");
            TreatmentCourse course = system.createTreatmentCourse(visit, days, readItem());
            visits.put(visit, course);
            System.out.println(course.getCourseID() + " created. Open My courses to manage it.");
        }
    }

    // Restricts clinical changes to the practitioner responsible for this course.
    private void practitionerAction(String option) {
        if (clinician == null || current.getPractitioner() != clinician) {
            throw new IllegalStateException("This course is not assigned to you.");
        }
        if (current.getStatus() == CourseStatus.CANCELLED && option.equals("1")) {
            current.resume(money("Restart fee"));
            System.out.println("Restarted. The patient must agree to the updated cost.");
            return;
        }
        if (current.getStatus() != CourseStatus.ACTIVE) {
            throw new IllegalStateException("Select an active course.");
        }
        switch (option) {
            case "1": current.addItem(readItem()); break;
            case "2": current.changeDuration(count("Days")); break;
            case "3": prescription(); break;
            case "4":
                ClinicalReport report = new ClinicalReport(lastItem(), clinician,
                        LocalDate.now(), ask("Findings"), money("Report fee"));
                String file = ask("File name or - to skip");
                if (!file.equals("-")) report.attachDocument(file);
                current.addReport(report);
                break;
            case "5": refer(); break;
            case "6": updateRecord(current.getPatient()); break;
            case "7": system.completeTreatment(current, LocalDate.now()); break;
            case "8": cancelCourse(); break;
            default: System.out.println("Choose a listed option.");
        }
    }

    // Lets the assigned practitioner update medical history and allergies.
    private void updateRecord(Patient patient) {
        MedicalRecord record = patient.getMedicalRecord();
        record.printRecord();
        String action = ask("1 Add history, 2 Add allergy, 0 Back");
        if ("1".equals(action)) record.addEntry(ask("History"));
        if ("2".equals(action)) record.addAllergy(ask("Allergy"));
    }

    // Shows insurance details without changing them.
    private void showPolicies(Patient patient) {
        if (patient.getPolicies().isEmpty()) System.out.println("No policies recorded.");
        for (InsurancePolicy policy : patient.getPolicies()) {
            System.out.println(policy.getPolicyNumber() + " | Cover GBP " + policy.getAmountCovered()
                    + " | Surcharge " + policy.getSurchargePercentage() + "%");
        }
    }

    // Keeps policy entry and the manager directory in the admin menu.
    private void adminMenu() {
        while (true) {
            System.out.println("\nADMINISTRATOR | Olivia Parker");
            System.out.println("1. Add policy\n2. View policies\n3. Site managers\n0. Sign out");
            String action = ask("Please select an option");
            if ("0".equals(action)) return;
            attempt(() -> {
                if ("3".equals(action)) {
                    System.out.println(manager.getPersonID() + " | " + manager.getName()
                            + " | " + manager.getSiteName());
                } else if ("1".equals(action) || "2".equals(action)) {
                    Patient patient = system.findPatient(ask("Patient ID").toUpperCase(Locale.ROOT));
                    System.out.println(patient.getName() + " | " + patient.getPersonID());
                    showPolicies(patient);
                    if ("1".equals(action)) {
                        patient.addPolicy(new InsurancePolicy(ask("Policy number"), patient, insurer,
                                money("Surcharge percentage"), money("Cover per course"), true));
                        System.out.println("Policy added.");
                    }
                } else {
                    System.out.println("Choose a listed option.");
                }
            });
        }
    }

    // Gives the site manager a read-only list of all courses.
    private void managerList() {
        System.out.println("SITE MANAGER | " + manager.getName());
        List<TreatmentCourse> courses = manager.requestCourseList(system);
        if (courses.isEmpty()) System.out.println("No courses yet.");
        for (TreatmentCourse course : courses) {
            System.out.println(course.getPatient().getName() + " | " + summary(course));
        }
    }

    // Inheritance: Both options return a TreatmentItem.
    private TreatmentItem readItem() {
        String id = "T" + (++sequence);
        String choice = ask("1 Consultation, 2 Operation");
        if ("1".equals(choice)) {
            return new Consultation(id, "Consultation", LocalDate.now(), money("Session fee"));
        }
        if ("2".equals(choice)) {
            String name = ask("Procedure name");
            return new Operation(id, name, LocalDate.now(), name, money("Theatre fee"));
        }
        throw new IllegalArgumentException("Invalid treatment type.");
    }

    // Links new reports and prescriptions to the latest treatment.
    private TreatmentItem lastItem() {
        List<TreatmentItem> items = current.getItems();
        return items.get(items.size() - 1);
    }

    // Manages the latest prescription and charges only when issued.
    private void prescription() {
        if (current.getStatus() != CourseStatus.ACTIVE) {
            throw new IllegalStateException("Select an active course.");
        }
        Prescription rx = latest.get(current);
        LocalDate today = LocalDate.now();
        if (rx != null) {
            System.out.println(rx.getPrescriptionID() + " " + rx.getStatus()
                    + " | Repeats left " + rx.getRemainingRepeats());
        }
        String action = ask("1 New and issue, 2 Repeat, 3 Suspend, 4 Cancel");
        if ("1".equals(action)) {
            String name = ask("Medicine name");
            Medicine medicine = new Medicine("M" + (++sequence), name, ask("Type"),
                    money("Unit price"), name);
            PrescriptionItem line = new PrescriptionItem(medicine, ask("Recorded dosage"),
                    ask("Recorded frequency"), count("Total units"), count("Days"));
            int repeats = Integer.parseInt(ask("Allowed repeats (0 or more)"));
            rx = new Prescription("RX" + (++sequence), current.getPatient(),
                    current.getPractitioner(), today, LocalDate.parse(ask("Expiry YYYY-MM-DD")),
                    repeats, line);
            current.addPrescription(lastItem(), rx);
            current.issueMedicine(rx, today);
            latest.put(current, rx);
        } else if (rx == null) {
            throw new IllegalStateException("Create a prescription first.");
        } else if ("2".equals(action)) {
            Prescription repeat = rx.repeatPrescription("RX" + (++sequence), today);
            current.addPrescription(current.getTreatmentFor(rx), repeat);
            current.issueMedicine(repeat, today);
        } else if ("3".equals(action)) {
            rx.suspend();
        } else if ("4".equals(action)) {
            rx.cancel();
        } else {
            throw new IllegalArgumentException("Invalid prescription action.");
        }
        System.out.println(rx.getStatus() + " | Repeats left " + rx.getRemainingRepeats());
    }

    // Records the referral and adds the other centre's service charge.
    private void refer() {
        ReferralDirection direction = ReferralDirection.valueOf(
                ask("Incoming or outgoing").toUpperCase(Locale.ROOT));
        MedicalCentre centre = new MedicalCentre("MC" + (++sequence),
                ask("Centre name"), ask("Address"), ask("Phone"));
        Referral referral = new Referral("R" + (++sequence), direction, centre,
                current.getPractitioner(), ask("Reason"), LocalDate.now());
        BigDecimal charge = money("External fee (0 if none)");
        referral.record(current);
        current.addExternalCost(charge);
        system.sendNotification(current.getPractitioner(), direction + " " + centre.getName());
    }

    // Bridge: Cash, card and insurance can all pay towards the same course.
    private void pay() {
        CourseBill bill = system.getBill(current);
        bill.getHistory().forEach(System.out::println);
        System.out.println("Balance = " + bill.getBalance());
        if (bill.getBalance().signum() == 0) {
            return;
        }
        // Keep the payment options open until the bill is paid or the patient goes back.
        while (bill.getBalance().signum() > 0) {
            String choice;
            if (bill.hasUsedInsurance()) {
                System.out.println("Pay remaining amount");
                choice = ask("1 Cash, 2 Card, 0 Back");
            } else {
                choice = ask("1 Cash, 2 Card, 3 Insurance, 0 Back");
            }
            switch (choice) {
                case "1":
                    CashPaymentProcessor cash = new CashPaymentProcessor(money("Cash received"));
                    if (bill.payBalance(cash)) {
                        System.out.println("Change = " + cash.calculateChange());
                    } else {
                        System.out.println("Insufficient cash.");
                    }
                    break;
                case "2":
                    String ref = ask("Test reference (no card details)");
                    boolean approved = "Y".equalsIgnoreCase(ask("Simulate approval? Y/N"));
                    if (!bill.payBalance(new CardPaymentProcessor(ref, approved))) {
                        System.out.println("Card declined.");
                    }
                    break;
                case "3":
                    if (bill.hasUsedInsurance()) {
                        System.out.println("Please choose cash or card.");
                        continue;
                    }
                    Patient patient = current.getPatient();
                    if (!patient.hasInsurance()) {
                        throw new IllegalStateException("No active policy. Ask the admin to add one.");
                    }
                    List<InsurancePolicy> policies = patient.getPolicies();
                    for (int i = 0; i < policies.size(); i++) {
                        InsurancePolicy policy = policies.get(i);
                        System.out.println((i + 1) + " " + policy.getPolicyNumber()
                                + " | Limit " + policy.getAmountCovered()
                                + " | Surcharge " + policy.getSurchargePercentage() + "%");
                    }
                    int index = count("Policy choice") - 1;
                    if (index >= policies.size()) {
                        throw new IllegalArgumentException("Unknown policy.");
                    }
                    bill.applyInsurance(policies.get(index));
                    System.out.println("Surcharge = " + bill.getSurcharge());
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Choose a listed payment method.");
            }
            System.out.println("Balance = " + bill.getBalance());
        }
        system.sendNotification(current.getPatient(), "Bill paid in full.");
    }
}