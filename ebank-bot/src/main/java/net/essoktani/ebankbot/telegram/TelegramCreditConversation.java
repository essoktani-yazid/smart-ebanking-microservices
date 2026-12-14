package net.essoktani.ebankbot.telegram;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
class TelegramCreditConversation {
    private static final Logger log = LoggerFactory.getLogger(TelegramCreditConversation.class);
    private static final String CONFIRM = "CONFIRMER ";
    private final Map<Long, Draft> drafts = new ConcurrentHashMap<>();
    private final CreditMcpClient mcp;

    TelegramCreditConversation(CreditMcpClient mcp) {
        this.mcp = mcp;
    }

    String respond(long sender, boolean privateChat, String input) {
        String command = input.split("\\s+", 2)[0].split("@", 2)[0].toLowerCase(Locale.ROOT);
        boolean creditCommand = switch (command) {
            case "/lier", "/credit", "/annuler", "/aidecredit", "/suivi", "confirmer" -> true;
            default -> false;
        };
        if (!privateChat) {
            return creditCommand ? "Ouvrez une conversation privée avec le bot pour le parcours crédit." : null;
        }

        try {
            return switch (command) {
                case "/aidecredit" -> "Commandes crédit : /lier CODE, /credit, /annuler et /suivi [référence].";
                case "/lier" -> link(sender, input);
                case "/credit" -> startDraft(sender);
                case "/suivi" -> status(sender, input);
                case "/annuler" -> {
                    drafts.remove(sender);
                    yield "Brouillon annulé.";
                }
                default -> advance(sender, command, input);
            };
        } catch (RuntimeException unavailable) {
            log.warn("L’appel MCP crédit a échoué ({})", unavailable.getClass().getSimpleName());
            return "Le service crédit est momentanément indisponible. Réessayez dans quelques instants.";
        }
    }

    private String link(long sender, String input) {
        String[] parts = input.split("\\s+", 2);
        if (parts.length != 2) {
            return "Générez le code dans Angular, puis envoyez /lier suivi du code.";
        }
        return CreditMcpClient.message(mcp.call("credit_telegram_link",
                Map.of("telegramId", sender, "code", parts[1].strip())));
    }

    private String status(long sender, String input) {
        String[] parts = input.split("\\s+", 2);
        String reference = parts.length == 2 ? parts[1].strip() : "";
        return CreditMcpClient.message(mcp.call("credit_telegram_status",
                Map.of("telegramId", sender, "reference", reference)));
    }

    private String startDraft(long sender) {
        var result = mcp.call("credit_telegram_identity", Map.of("telegramId", sender));
        if (Boolean.TRUE.equals(result.isError())) {
            return CreditMcpClient.message(result);
        }
        if (!(result.structuredContent() instanceof Map<?, ?> identity) || !(identity.get("linkId") instanceof String linkId)) {
            throw new IllegalStateException("Identifiant d’association MCP absent.");
        }
        Instant now = Instant.now();
        drafts.entrySet().removeIf(entry -> entry.getValue().expired(now));
        drafts.put(sender, new Draft(UUID.randomUUID(), linkId, now.plusSeconds(600), null, null));
        return "Quel montant souhaitez-vous emprunter en MAD ?";
    }

    private String advance(long sender, String command, String input) {
        Draft draft = drafts.get(sender);
        if (draft == null) {
            return "confirmer".equals(command) ? "Aucun brouillon à confirmer. Envoyez /credit." : null;
        }
        if (draft.expired(Instant.now())) {
            drafts.remove(sender, draft);
            return "Le brouillon a expiré. Envoyez /credit pour recommencer.";
        }
        if (draft.amount() == null) {
            return collectAmount(sender, draft, input);
        }
        if (draft.months() == null) {
            return collectDuration(sender, draft, input);
        }
        String confirmation = CONFIRM + draft.id().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        if (!confirmation.equals(input.toUpperCase(Locale.ROOT))) {
            return "Pour déposer la demande, envoyez " + confirmation + ". Pour quitter, envoyez /annuler.";
        }
        var result = mcp.call("credit_telegram_submit", Map.of("telegramId", sender, "linkId", draft.linkId(),
                "submissionId", draft.id().toString(), "amount", draft.amount().toPlainString(),
                "durationMonths", draft.months()));
        if (!Boolean.TRUE.equals(result.isError())) {
            drafts.remove(sender, draft);
        }
        return CreditMcpClient.message(result);
    }

    private String collectAmount(long sender, Draft draft, String input) {
        if (!input.matches("[0-9]{1,12}([.,][0-9]{1,2})?")) {
            return "Indiquez un montant positif, par exemple 25000 ou 25000,50.";
        }
        BigDecimal amount = new BigDecimal(input.replace(',', '.'));
        if (amount.signum() <= 0) {
            return "Indiquez un montant supérieur à zéro.";
        }
        drafts.replace(sender, draft, new Draft(draft.id(), draft.linkId(), draft.expiresAt(), amount, null));
        return "Sur combien de mois souhaitez-vous rembourser le crédit (1 à 360) ?";
    }

    private String collectDuration(long sender, Draft draft, String input) {
        if (!input.matches("[0-9]{1,3}") || Integer.parseInt(input) < 1 || Integer.parseInt(input) > 360) {
            return "Indiquez une durée entière de 1 à 360 mois.";
        }
        drafts.replace(sender, draft, new Draft(draft.id(), draft.linkId(), draft.expiresAt(), draft.amount(), Integer.valueOf(input)));
        return "Récapitulatif : " + draft.amount().toPlainString() + " MAD sur " + Integer.parseInt(input) + " mois.\n"
                + "Pour déposer la demande, envoyez " + CONFIRM + draft.id().toString().substring(0, 8).toUpperCase(Locale.ROOT)
                + ". Pour annuler, envoyez /annuler.";
    }

    private record Draft(UUID id, String linkId, Instant expiresAt, BigDecimal amount, Integer months) {
        boolean expired(Instant now) {
            return !now.isBefore(expiresAt);
        }
    }
}
