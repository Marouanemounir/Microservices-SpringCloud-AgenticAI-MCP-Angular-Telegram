package ma.enset.creditservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:tg", "spring.datasource.username=sa",
        "spring.datasource.password=", "eureka.client.enabled=false",
        "outbox.initial-delay=3600000", "spring.kafka.admin.auto-create=false"})
class TelegramServiceTest {
    @Autowired
    TelegramService service;

    @Test
    void leCodeNeSertQuUneFois() {
        String code = service.creerCode(1L);
        assertEquals("Compte associé.", service.associerTelegram(10, code));
        assertEquals("Code invalide ou expiré.", service.associerTelegram(11, code));
    }
}
