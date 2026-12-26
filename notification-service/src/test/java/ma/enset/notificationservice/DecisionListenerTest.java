package ma.enset.notificationservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:notif", "spring.datasource.username=sa",
        "spring.datasource.password=", "eureka.client.enabled=false", "spring.kafka.listener.auto-startup=false"})
class DecisionListenerTest {
    @Autowired
    DecisionListener listener;
    @Autowired
    NotificationRepository repository;

    @Test
    void unEvenementRejoueNeCreePasDeDoublon() {
        String event = """
                {"eventId":"e1","type":"DECISION_PRISE","reference":"CR-1","customerId":1,"statut":"ACCEPTEE","motif":"ok"}""";
        listener.recevoir(event);
        listener.recevoir(event);
        assertEquals(1, repository.count());
    }
}
