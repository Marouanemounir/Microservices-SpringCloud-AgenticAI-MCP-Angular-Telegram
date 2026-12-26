package ma.enset.creditservice;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Outils MCP appelés par le bot : le client est toujours retrouvé à partir du lien vérifié
@Service
public class TelegramService {
    private record Code(Long customerId, Instant expiration) {}

    private final Map<String, Code> codes = new ConcurrentHashMap<>();
    private final TelegramLienRepository liens;

    public TelegramService(TelegramLienRepository liens) {
        this.liens = liens;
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
}
