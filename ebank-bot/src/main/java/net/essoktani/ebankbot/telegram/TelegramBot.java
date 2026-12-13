package net.essoktani.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import net.essoktani.ebankbot.agents.EbankAIAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.BotSession;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Component
public class TelegramBot extends TelegramLongPollingBot {
    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);
    private final String username;
    private final EbankAIAgent aiAgent;
    private final TelegramCreditConversation credit;
    private BotSession session;

    public TelegramBot(EbankAIAgent aiAgent, TelegramCreditConversation credit,
                       @Value("${telegram.token}") String token, @Value("${telegram.username}") String username,
                       @Value("${telegram.api-base-url}") String baseUrl) {
        super(options(baseUrl), token);
        this.aiAgent = aiAgent;
        this.credit = credit;
        this.username = username;
    }

    @PostConstruct
    void registerTelegramBot() {
        if (getBotToken().isBlank()) {
            log.info("Telegram désactivé : TELEGRAM_TOKEN est absent.");
            return;
        }
        try {
            session = new TelegramBotsApi(DefaultBotSession.class).registerBot(this);
            log.info("Bot Telegram {} enregistré.", username);
        } catch (TelegramApiException failure) {
            log.warn("L’enregistrement du bot Telegram a échoué ({})", failure.getClass().getSimpleName());
        }
    }

    @PreDestroy
    void stopTelegramBot() {
        if (session != null && session.isRunning()) {
            session.stop();
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage()) {
            return;
        }
        var message = update.getMessage();
        if (message.getFrom() == null || Boolean.TRUE.equals(message.getFrom().getIsBot())) {
            return;
        }
        Long chatId = message.getChatId();
        String query = message.hasText() ? message.getText() : message.getCaption();
        if (query == null || query.isBlank()) {
            sendMessage(chatId, "Je peux traiter les messages texte pour le moment.");
            return;
        }
        String creditReply = credit.respond(message.getFrom().getId(), message.getChat().isUserChat(), query.strip());
        if (creditReply != null) {
            sendMessage(chatId, creditReply);
            return;
        }
        try {
            SendChatAction action = new SendChatAction();
            action.setChatId(chatId.toString());
            action.setAction(ActionType.TYPING);
            execute(action);
            sendMessage(chatId, aiAgent.chat(new Prompt(query), "telegram-" + chatId));
        } catch (Exception failure) {
            log.warn("L’assistant Telegram a rencontré une erreur ({})", failure.getClass().getSimpleName());
            sendMessage(chatId, "Une erreur s’est produite lors du traitement de votre demande.");
        }
    }

    private void sendMessage(Long chatId, String text) {
        try {
            execute(new SendMessage(chatId.toString(), text));
        } catch (TelegramApiException failure) {
            log.warn("L’envoi d’un message Telegram a échoué ({})", failure.getClass().getSimpleName());
        }
    }

    private static DefaultBotOptions options(String baseUrl) {
        var options = new DefaultBotOptions();
        options.setBaseUrl(baseUrl);
        return options;
    }

    @Override
    public String getBotUsername() {
        return username;
    }
}
