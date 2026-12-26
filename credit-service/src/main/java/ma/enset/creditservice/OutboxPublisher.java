package ma.enset.creditservice;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@EnableScheduling
public class OutboxPublisher {
    private final EvenementRepository repository;
    private final KafkaTemplate<String, String> kafka;

    public OutboxPublisher(EvenementRepository repository, KafkaTemplate<String, String> kafka) {
        this.repository = repository;
        this.kafka = kafka;
    }

    @Bean
    NewTopic creditEvents() {
        return new NewTopic("credit-events", 1, (short) 1);
    }

    // En cas d'échec, l'événement reste non publié et sera renvoyé au prochain passage
    @Scheduled(fixedDelay = 2000, initialDelayString = "${outbox.initial-delay:2000}")
    void publier() throws Exception {
        for (Evenement e : repository.findByPublieFalseOrderByDate()) {
            kafka.send("credit-events", e.getReference(), e.getContenu()).get(10, TimeUnit.SECONDS);
            e.marquerPublie();
            repository.save(e);
        }
    }
}
