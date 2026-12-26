package ma.enset.notificationservice;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class DecisionListener {
    private final NotificationRepository repository;
    private final JsonMapper json;

    public DecisionListener(NotificationRepository repository, JsonMapper json) {
        this.repository = repository;
        this.json = json;
    }

    @KafkaListener(topics = "credit-events")
    public void recevoir(String contenu) {
        JsonNode e = json.readTree(contenu);
        if (!e.path("type").asString().equals("DECISION_PRISE")) return;
        String id = e.path("eventId").asString();
        if (repository.existsById(id)) return;
        repository.save(new Notification(id, e.path("customerId").asLong(),
                "Votre demande " + e.path("reference").asString() + " est " + e.path("statut").asString()
                        + " : " + e.path("motif").asString()));
    }
}
