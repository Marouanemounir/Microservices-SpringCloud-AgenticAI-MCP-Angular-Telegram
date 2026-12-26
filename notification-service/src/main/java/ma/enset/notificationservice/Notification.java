package ma.enset.notificationservice;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
public class Notification {
    @Id
    private String eventId; // clé primaire : un événement reçu deux fois ne crée qu'une notification
    private Long customerId;
    private String message;
    private Instant date;

    protected Notification() {
    }

    Notification(String eventId, Long customerId, String message) {
        this.eventId = eventId;
        this.customerId = customerId;
        this.message = message;
        this.date = Instant.now();
    }

    public String getEventId() { return eventId; }
    public String getMessage() { return message; }
    public Instant getDate() { return date; }
}
