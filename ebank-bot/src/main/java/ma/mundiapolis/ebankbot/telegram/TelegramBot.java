package ma.mundiapolis.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import ma.mundiapolis.ebankbot.agents.EBankAiAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Component
@ConditionalOnExpression("!'${telegram.bot.token:}'.isEmpty()")
public class TelegramBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);
    private static final int MAX_LENGTH = 4096;

    private final EBankAiAgent agent;
    private final String username;

    public TelegramBot(EBankAiAgent agent,
                       @Value("${telegram.bot.token}") String token,
                       @Value("${telegram.bot.username}") String username) {
        super(token);
        this.agent = agent;
        this.username = username;
    }

    @PostConstruct
    void register() {
        try {
            new TelegramBotsApi(DefaultBotSession.class).registerBot(this);
        } catch (TelegramApiException e) {
            log.error("Bot Telegram non demarre : {}", e.getMessage());
        }
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }
        String chatId = update.getMessage().getChatId().toString();
        String query = update.getMessage().getText();
        try {
            // Affiche "en train d'ecrire..." pendant que le LLM repond
            execute(SendChatAction.builder().chatId(chatId).action(ActionType.TYPING.toString()).build());
            String response;
            try {
                response = agent.chat(new Prompt(query), "telegram-" + chatId);
            } catch (RuntimeException e) {
                log.error("Erreur de l'agent (Telegram)", e);
                response = "Désolé, une erreur est survenue.";
            }
            for (int i = 0; i < response.length(); i += MAX_LENGTH) {
                String part = response.substring(i, Math.min(response.length(), i + MAX_LENGTH));
                execute(SendMessage.builder().chatId(chatId).text(toHtml(part)).parseMode(ParseMode.HTML).build());
            }
        } catch (TelegramApiException e) {
            log.error("Envoi Telegram impossible : {}", e.getMessage());
        }
    }

    // Le LLM repond en Markdown, Telegram n'accepte que quelques balises HTML
    static String toHtml(String markdown) {
        return markdown
                .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                // Tableaux : on retire la ligne |---|---| et les barres aux extremites
                .replaceAll("(?m)^[ \\t]*\\|[ \\t:|-]+\\|[ \\t]*\\R?", "")
                .replaceAll("(?m)^[ \\t]*\\|[ \\t]*(.+?)[ \\t]*\\|[ \\t]*$", "$1")
                // Titres et gras
                .replaceAll("(?m)^#{1,6}[ \\t]+(.+)$", "<b>$1</b>")
                .replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>")
                // Listes
                .replaceAll("(?m)^([ \\t]*)[*-][ \\t]+", "$1• ");
    }
}
