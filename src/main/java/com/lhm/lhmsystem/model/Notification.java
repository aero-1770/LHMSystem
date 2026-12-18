package com.lhm.lhmsystem.model;

import java.time.LocalDateTime;
import java.util.Objects;

// Association: A notification has one recipient.
public class Notification {

    // Encapsulation: Keeps these details private.
    private final String notificationID;
    private final Person recipient;
    private final String message;
    private LocalDateTime sentAt;

    // Saves the message and the person receiving it.
    public Notification(String notificationID, Person recipient, String message) {
        this.notificationID = Person.required(notificationID, "Notification ID");
        this.recipient = Objects.requireNonNull(recipient);
        this.message = Person.required(message, "Message");
    }

    // Polymorphism: Uses the recipient's own role in the console message.
    public void send() {
        sentAt = LocalDateTime.now();
        System.out.println(recipient.getRole() + " " + recipient.getName() + ": " + message);
    }

    // Returns the last time the message was shown.
    public LocalDateTime getSentAt() {
        return sentAt;
    }

    // Returns the notification ID.
    public String getNotificationID() {
        return notificationID;
    }

    // Returns the recipient.
    public Person getRecipient() {
        return recipient;
    }

    // Returns the message.
    public String getMessage() {
        return message;
    }
}