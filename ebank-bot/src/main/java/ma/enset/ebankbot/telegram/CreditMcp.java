package ma.enset.ebankbot.telegram;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class CreditMcp implements OutilsCredit {
    private static final String INDISPONIBLE = "Le service de crédit est indisponible. Réessayez plus tard.";
    private final List<McpSyncClient> clients;

    public CreditMcp(List<McpSyncClient> clients) {
        this.clients = clients;
    }

    @Override
    public String appeler(String outil, Map<String, Object> arguments) {
        try {
            McpSyncClient credit = clients.stream()
                    .filter(c -> c.getClientInfo().name().endsWith("credit")).findFirst().orElseThrow();
            McpSchema.CallToolResult resultat = credit.callTool(new McpSchema.CallToolRequest(outil, arguments));
            if (Boolean.TRUE.equals(resultat.isError())) return INDISPONIBLE;
            return ((McpSchema.TextContent) resultat.content().get(0)).text();
        } catch (Exception e) {
            return INDISPONIBLE;
        }
    }
}
