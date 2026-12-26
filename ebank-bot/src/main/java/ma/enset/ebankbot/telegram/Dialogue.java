package ma.enset.ebankbot.telegram;

import org.springframework.stereotype.Component;

import java.util.Map;

// Dialogue piloté par le code (et non par le modèle IA)
@Component
public class Dialogue {
    private static final String AIDE = "Commandes : /lier CODE (code généré dans l'application web).";
    private final OutilsCredit outils;

    public Dialogue(OutilsCredit outils) {
        this.outils = outils;
    }

    public String repondre(long chatId, String texte) {
        String message = texte.trim();
        if (message.startsWith("/lier "))
            return outils.appeler("associerTelegram", Map.of("chatId", chatId, "code", message.substring(6)));
        return AIDE;
    }
}
