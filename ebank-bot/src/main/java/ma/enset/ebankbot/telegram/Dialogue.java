package ma.enset.ebankbot.telegram;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

// Dialogue piloté par le code (et non par le modèle IA)
@Component
public class Dialogue {
    private static final String AIDE = "Commandes : /lier CODE (code généré dans l'application web), /credit, /statut, /annuler.";
    private static final Pattern MONTANT_ENTIER = Pattern.compile("(?:[0-9]{1,9}|[0-9]{1,3}(?:[ \u00A0\u202F][0-9]{3}){1,2})");
    private static final Pattern DUREE_ENTIERE = Pattern.compile("[0-9]{1,9}");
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
        if (saisie.montant() == null) {
            if (!MONTANT_ENTIER.matcher(message).matches())
                return "Indiquez un montant en MAD entiers, par exemple 20 000, ou /annuler.";
            String chiffres = message.replace(" ", "").replace("\u00A0", "").replace("\u202F", "");
            saisies.put(chatId, new Saisie(Double.valueOf(chiffres), null));
            return "Sur combien de mois ?";
        }
        if (!DUREE_ENTIERE.matcher(message).matches())
            return "Indiquez une durée en mois entiers, par exemple 24, ou /annuler.";
        int duree = Integer.parseInt(message);
        saisies.put(chatId, new Saisie(saisie.montant(), duree));
        return "Récapitulatif : " + saisie.montant().longValue() + " MAD sur " + duree
                + " mois. Répondez OUI pour confirmer.";
    }
}
