package ma.enset.ebankbot;

import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Map;

// Jeton "client credentials" du bot, ajouté à chaque requête MCP
@Configuration
public class ServiceTokenConfig {
    private String token;
    private Instant expiration = Instant.MIN;

    @Bean
    McpSyncHttpClientRequestCustomizer bearerToken(@Value("${bot.token-uri}") String uri,
                                                   @Value("${bot.client-secret}") String secret) {
        return (builder, method, endpoint, body, context) ->
                builder.header("Authorization", "Bearer " + token(uri, secret));
    }

    private synchronized String token(String uri, String secret) {
        if (Instant.now().isAfter(expiration)) {
            var form = new LinkedMultiValueMap<String, String>();
            form.add("grant_type", "client_credentials");
            form.add("client_id", "ebank-bot");
            form.add("client_secret", secret);
            Map<?, ?> response = RestClient.create().post().uri(uri)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form)
                    .retrieve().body(Map.class);
            token = (String) response.get("access_token");
            expiration = Instant.now().plusSeconds(((Number) response.get("expires_in")).longValue() - 30);
        }
        return token;
    }
}
