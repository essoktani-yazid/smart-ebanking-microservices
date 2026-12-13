package net.essoktani.creditservice;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
class TelegramCreditTools {
    private final TelegramLinks links;
    private final CreditService credits;

    TelegramCreditTools(TelegramLinks links, CreditService credits) {
        this.links = links;
        this.credits = credits;
    }

    @McpTool(name = "credit_telegram_link", description = "Associer l’identité Telegram vérifiée avec un code E-Bank.")
    public CallToolResult link(long telegramId, String code) {
        return execute(() -> {
            links.redeem(telegramId, code);
            return reply("Votre compte Telegram est maintenant associé. Envoyez /credit pour déposer une demande.");
        });
    }

    @McpTool(name = "credit_telegram_identity", description = "Vérifier l’association de l’expéditeur Telegram.")
    public CallToolResult identity(long telegramId) {
        return execute(() -> CallToolResult.builder()
                .structuredContent(Map.of("linkId", links.identity(telegramId).linkId().toString()))
                .addTextContent("Compte Telegram associé.").build());
    }

    @McpTool(name = "credit_telegram_submit", description = "Déposer une demande explicitement confirmée sur Telegram.")
    public CallToolResult submit(long telegramId, UUID linkId, UUID submissionId, String amount, int durationMonths) {
        return execute(() -> {
            var request = credits.submitFromTelegram(telegramId, linkId, submissionId, new BigDecimal(amount), durationMonths);
            return reply("Demande enregistrée. Référence : " + request.reference());
        });
    }

    private CallToolResult execute(Supplier<CallToolResult> action) {
        try {
            return action.get();
        } catch (ResponseStatusException badRequest) {
            return CallToolResult.builder().isError(true).addTextContent(badRequest.getReason()).build();
        } catch (IllegalArgumentException badInput) {
            return CallToolResult.builder().isError(true).addTextContent("Paramètres de crédit invalides.").build();
        }
    }

    private static CallToolResult reply(String text) {
        return CallToolResult.builder().addTextContent(text).build();
    }
}
