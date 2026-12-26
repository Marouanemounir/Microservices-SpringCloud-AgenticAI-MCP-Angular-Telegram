package ma.enset.creditservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:test", "spring.datasource.username=sa",
        "spring.datasource.password=", "eureka.client.enabled=false",
        "outbox.initial-delay=3600000", "spring.kafka.admin.auto-create=false"})
class DemandeServiceTest {
    @Autowired
    DemandeService service;

    @Test
    void uneDemandeTraiteeConserveSaDecision() {
        Demande d = service.deposer(1L, BigDecimal.valueOf(20_000), 24, Demande.Canal.ANGULAR);
        assertEquals(Demande.Statut.EN_ATTENTE, d.getStatut());
        service.decider(d.getReference(), true, "Revenus suffisants");
        assertThrows(ResponseStatusException.class, () -> service.decider(d.getReference(), false, "Non"));
    }

    @Test
    void unMontantInvalideEstRefuse() {
        assertThrows(ResponseStatusException.class,
                () -> service.deposer(1L, BigDecimal.TEN, 24, Demande.Canal.ANGULAR));
    }
}
