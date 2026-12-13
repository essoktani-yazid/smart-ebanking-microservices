package net.essoktani.ebankbot.telegram;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@Component
class CreditMcpClient {
    private final RestClient http;
    private final String issuer;
    private final String secret;
    private final String mcpUrl;
    private String token;
    private Instant refreshAt = Instant.EPOCH;

    CreditMcpClient(@Value("${ebank.credit.keycloak-issuer}") String issuer,
                    @Value("${ebank.credit.bot-secret}") String secret,
                    @Value("${ebank.credit.mcp-url}") String mcpUrl) {
        this.issuer = issuer;
        this.secret = secret;
        this.mcpUrl = mcpUrl;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.http = RestClient.builder().requestFactory(factory).build();
    }

    CallToolResult call(String tool, Map<String, Object> arguments) {
        String bearer = accessToken();
        var transport = HttpClientStreamableHttpTransport.builder(mcpUrl)
                .connectTimeout(Duration.ofSeconds(3))
                .openConnectionOnStartup(false)
                .httpRequestCustomizer((builder, method, uri, body, context) ->
                        builder.setHeader("Authorization", "Bearer " + bearer))
                .build();
        try (var client = McpClient.sync(transport).requestTimeout(Duration.ofSeconds(6))
                .initializationTimeout(Duration.ofSeconds(6)).build()) {
            client.initialize();
            return client.callTool(new CallToolRequest(tool, arguments));
        }
    }

    static String message(CallToolResult result) {
        return result.content().stream().filter(TextContent.class::isInstance)
                .map(TextContent.class::cast).map(TextContent::text).findFirst()
                .orElse("Le service crédit n’a renvoyé aucun message.");
    }

    private synchronized String accessToken() {
        if (Instant.now().isBefore(refreshAt)) {
            return token;
        }
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        JsonNode response = http.post().uri(issuer + "/protocol/openid-connect/token")
                .headers(headers -> headers.setBasicAuth("credit-telegram", secret))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form).retrieve().body(JsonNode.class);
        if (response == null || !response.hasNonNull("access_token")) {
            throw new IllegalStateException("Jeton du service Telegram absent.");
        }
        token = response.get("access_token").asText();
        refreshAt = Instant.now().plusSeconds(Math.max(0, response.path("expires_in").asLong() - 15));
        return token;
    }
}
