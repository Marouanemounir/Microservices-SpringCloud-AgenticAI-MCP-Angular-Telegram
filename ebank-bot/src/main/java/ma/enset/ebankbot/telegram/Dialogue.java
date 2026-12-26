package ma.enset.ebankbot.telegram;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Dialogue piloté par le code (et non par le modèle IA)
@Component
public class Dialogue {
    private static final String AIDE = "Commandes : /lier CODE (code généré dans l'application web), /credit, /statut, /annuler.";
    private final OutilsCredit outils;
    private final Map<Long, Saisie> saisies = new ConcurrentHashMap<>();

    private record Saisie(Double montant, Integer duree) {}

    public Dialogue(OutilsCredit outils) {
        this.outils = outils;
    }

    public String repondre(long chatId, String texte) {
        String message = texte.trim();
        if (message.startsWith("/lier "))
            return outils.appeler("associerTelegram", Map.of("chatId", chatId, "code", message.substring(6)));
        if (message.equalsIgnoreCase("/statut"))
            return outils.appeler("mesDemandesTelegram", Map.of("chatId", chatId));
        if (message.equalsIgnoreCase("/annuler")) {
            saisies.remove(chatId);
            return "Demande annulée.";
        }
        if (message.equalsIgnoreCase("/credit")) {
            saisies.put(chatId, new Saisie(null, null));
            return "Quel montant souhaitez-vous (MAD) ?";
        }
        Saisie saisie = saisies.get(chatId);
        if (saisie == null) return AIDE;
        if (saisie.duree() != null) {
            saisies.remove(chatId);
            if (!message.equalsIgnoreCase("oui")) return "Demande annulée, rien n'a été enregistré.";
            return outils.appeler("deposerDemandeTelegram",
                    Map.of("chatId", chatId, "montant", saisie.montant(), "duree", saisie.duree()));
        }
        String nombre = message.replaceAll("[^0-9]", "");
        if (nombre.isEmpty() || nombre.length() > 9) return "Indiquez un nombre, ou /annuler.";
        if (saisie.montant() == null) {
            saisies.put(chatId, new Saisie(Double.valueOf(nombre), null));
            return "Sur combien de mois ?";
        }
        saisies.put(chatId, new Saisie(saisie.montant(), Integer.valueOf(nombre)));
        return "Récapitulatif : " + saisie.montant().longValue() + " MAD sur " + nombre
                + " mois. Répondez OUI pour confirmer.";
    }
}
