package com.lhm.lhmsystem;

import java.io.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConsoleTest {

    // Sends sample answers to the console and restores the original streams afterwards.
    private String runSession(String... answers) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        String input = String.join("\n", answers) + "\n";
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(output));
            LHMSystem.main(new String[0]);
            return output.toString();
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    // A wrong PIN keeps the practitioner menu closed.
    @Test
    void wrongPin() {
        String log = runSession("2", "DOC001", "0000", "0");
        assertTrue(log.contains("Incorrect user ID or PIN"));
        assertFalse(log.contains("Assigned appointments"));
    }

    // Sarah sees only her two courses and no clinical editing options.
    @Test
    void patientPrivacy() {
        String log = runSession("2", "PAT001", "1234", "3", "1", "0", "0", "0");
        assertTrue(log.contains("TC1 |"));
        assertTrue(log.contains("TC3 |"));
        assertFalse(log.contains("TC2 |"));
        assertFalse(log.contains("TC4 |"));
        assertFalse(log.contains("Add treatment"));
    }

    // The patient can pay by cash straight after insurance.
    @Test
    void remainingPaymentMenu() {
        String log = runSession("2", "PAT001", "1234", "3", "2", "1", "3", "1",
                "1", "30", "0", "0", "0");
        assertTrue(log.contains("Balance = 28.00"));
        assertTrue(log.contains("Pay remaining amount"));
        assertTrue(log.contains("1 Cash, 2 Card, 0 Back"));
        assertTrue(log.contains("Change = 2.00"));
        assertTrue(log.contains("Bill paid in full"));
    }

    // The second practitioner sees only the assigned courses.
    @Test
    void practitionerAssignments() {
        String log = runSession("2", "DOC002", "1357", "2", "0", "0", "0");
        assertTrue(log.contains("TC2 |"));
        assertFalse(log.contains("TC1 |"));
    }

    // The site manager can view all four courses.
    @Test
    void managerList() {
        String log = runSession("2", "SM001", "4321", "0");
        for (int number = 1; number <= 4; number++) {
            assertTrue(log.contains("TC" + number + " |"));
        }
    }

    // An admin can view the site manager directory.
    @Test
    void adminAccess() {
        String log = runSession("2", "ADM001", "5678", "3", "0", "0");
        assertTrue(log.contains("SM001 | Michael Brown | LHM Central Clinic"));
    }
}