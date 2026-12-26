package ma.enset.creditservice;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

// Outils MCP appelés par le bot : le client est toujours retrouvé à partir du lien vérifié
@Service
public class TelegramService {
    private record Code(Long customerId, Instant expiration) {}

    private final Map<String, Code> codes = new ConcurrentHashMap<>();
    private final TelegramLienRepository liens;
    private final DemandeService demandes;

    public TelegramService(TelegramLienRepository liens, DemandeService demandes) {
        this.liens = liens;
        this.demandes = demandes;
    }

    public String creerCode(Long customerId) {
        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        codes.put(code, new Code(customerId, Instant.now().plusSeconds(300)));
        return code;
    }

    @McpTool(description = "Associer un chat Telegram avec un code à usage unique")
    public String associerTelegram(long chatId, String code) {
        Code trouve = codes.remove(code.trim().toUpperCase());
        if (trouve == null || Instant.now().isAfter(trouve.expiration()))
            return "Code invalide ou expiré.";
        liens.save(new TelegramLien(chatId, trouve.customerId()));
        return "Compte associé.";
    }

    @McpTool(description = "Déposer une demande de crédit confirmée par le client")
    public String deposerDemandeTelegram(long chatId, double montant, int duree) {
        var lien = liens.findById(chatId).orElse(null);
        if (lien == null) return "Compte non associé. Utilisez /lier CODE.";
        try {
            Demande d = demandes.deposer(lien.getCustomerId(), BigDecimal.valueOf(montant), duree,
                    Demande.Canal.TELEGRAM);
            return "Demande enregistrée. Référence : " + d.getReference();
        } catch (ResponseStatusException e) {
            return e.getReason();
        }
    }

    @McpTool(description = "Consulter le statut des demandes du client")
    public String mesDemandesTelegram(long chatId) {
        var lien = liens.findById(chatId).orElse(null);
        if (lien == null) return "Compte non associé. Utilisez /lier CODE.";
        String liste = demandes.duClient(lien.getCustomerId()).stream()
                .map(d -> d.getReference() + " : " + d.getMontant().longValue() + " MAD, " + d.getStatut())
                .collect(Collectors.joining("\n"));
        return liste.isEmpty() ? "Aucune demande." : liste;
    }
}
