package ma.enset.ebankbot.telegram;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DialogueTest {
    private final List<String> appels = new ArrayList<>();
    private final Dialogue dialogue = new Dialogue((outil, arguments) -> {
        appels.add(outil);
        return "ok";
    });

    @Test
    void rienNEstEnvoyeSansConfirmation() {
        for (String m : List.of("/credit", "20000", "24", "non", "/credit", "20000", "/annuler", "oui"))
            dialogue.repondre(1, m);
        assertEquals(List.of(), appels);
    }

    @Test
    void laConfirmationEnvoieLaDemande() {
        for (String m : List.of("/credit", "20 000", "24", "oui", "oui"))
            dialogue.repondre(1, m);
        assertEquals(List.of("deposerDemandeTelegram"), appels);
    }
}
