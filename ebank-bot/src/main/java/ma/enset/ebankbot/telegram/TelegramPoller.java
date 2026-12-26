package ma.enset.ebankbot.telegram;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.util.Map;

// Long polling : aucune URL publique nécessaire
@Component
@EnableScheduling
@ConditionalOnExpression("'${telegram.token:}' != ''")
public class TelegramPoller {
    private final Dialogue dialogue;
    private final RestClient api;
    private long offset;

    public TelegramPoller(Dialogue dialogue, @Value("${telegram.api}") String url,
                          @Value("${telegram.token}") String token) {
        this.dialogue = dialogue;
        this.api = RestClient.create(url + "/bot" + token);
    }

    @Scheduled(fixedDelay = 1000)
    void lire() {
        try {
            JsonNode reponse = api.get().uri("/getUpdates?timeout=20&offset=" + offset)
                    .retrieve().body(JsonNode.class);
            for (JsonNode update : reponse.path("result")) {
                offset = update.path("update_id").asLong() + 1;
                JsonNode message = update.path("message");
                // Conversations privées uniquement : un groupe partagerait le compte associé
                if (!message.path("chat").path("type").asString("").equals("private")) continue;
                long chatId = message.path("chat").path("id").asLong();
                String texte = dialogue.repondre(chatId, message.path("text").asString(""));
                api.post().uri("/sendMessage").body(Map.of("chat_id", chatId, "text", texte))
                        .retrieve().toBodilessEntity();
            }
        } catch (Exception e) {
            // Pas de message détaillé : l'URL contient le jeton du bot
            LoggerFactory.getLogger(getClass()).warn("Telegram : {}", e.getClass().getSimpleName());
        }
    }
}
