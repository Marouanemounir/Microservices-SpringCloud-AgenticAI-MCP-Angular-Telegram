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

    @Test
    void unMontantInvalideNeFaitPasAvancerLeDialogue() {
        dialogue.repondre(1, "/credit");
        for (String montant : List.of("-15000", "15000,50", "15000 MAD", "15 00", "1234567890")) {
            assertEquals("Indiquez un montant en MAD entiers, par exemple 20 000, ou /annuler.",
                    dialogue.repondre(1, montant));
        }
        assertEquals(List.of(), appels);
        assertEquals("Sur combien de mois ?", dialogue.repondre(1, "15\u202F000"));
    }

    @Test
    void uneDureeInvalideDoitEtreCorrigeeAvantLaConfirmation() {
        dialogue.repondre(1, "/credit");
        dialogue.repondre(1, "15000");
        for (String duree : List.of("-24", "2,4", "2 4", "24 mois", "OUI")) {
            assertEquals("Indiquez une durée en mois entiers, par exemple 24, ou /annuler.",
                    dialogue.repondre(1, duree));
        }
        assertEquals(List.of(), appels);
        assertEquals("Récapitulatif : 15000 MAD sur 24 mois. Répondez OUI pour confirmer.",
                dialogue.repondre(1, "24"));
        assertEquals("ok", dialogue.repondre(1, "OUI"));
        assertEquals(List.of("deposerDemandeTelegram"), appels);
    }
}
