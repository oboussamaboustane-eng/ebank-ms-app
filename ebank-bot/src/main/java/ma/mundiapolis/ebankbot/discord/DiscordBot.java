package ma.mundiapolis.ebankbot.discord;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import ma.mundiapolis.ebankbot.agents.EBankAiAgent;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnExpression("!'${discord.bot.token:}'.isEmpty()")
public class DiscordBot extends ListenerAdapter {

    private static final Logger log = LoggerFactory.getLogger(DiscordBot.class);

    private final EBankAiAgent agent;
    private final String token;
    private JDA jda;

    public DiscordBot(EBankAiAgent agent, @Value("${discord.bot.token}") String token) {
        this.agent = agent;
        this.token = token;
    }

    @PostConstruct
    void start() {
        try {
            jda = JDABuilder.createDefault(token).addEventListeners(this).build();
        } catch (RuntimeException e) {
            log.error("Bot Discord non demarre : {}", e.getMessage());
        }
    }

    @PreDestroy
    void stop() {
        if (jda != null) {
            jda.shutdown();
        }
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        // Ignorer les bots (dont lui-meme) ; sur un serveur, repondre seulement si mentionne
        if (event.getAuthor().isBot()) {
            return;
        }
        boolean mentioned = event.getMessage().getMentions().isMentioned(event.getJDA().getSelfUser());
        if (event.isFromGuild() && !mentioned) {
            return;
        }
        // L'appel au LLM est lent : ne pas bloquer le thread de Discord
        Thread.startVirtualThread(() -> answer(event));
    }

    private void answer(MessageReceivedEvent event) {
        String query = event.getMessage().getContentRaw()
                .replace(event.getJDA().getSelfUser().getAsMention(), "").trim();
        if (query.isEmpty()) {
            return;
        }
        event.getChannel().sendTyping().queue();
        String response;
        try {
            response = agent.chat(new Prompt(query), "discord-" + event.getAuthor().getId());
        } catch (RuntimeException e) {
            log.error("Erreur de l'agent (Discord)", e);
            response = "Désolé, une erreur est survenue.";
        }
        // Discord limite un message a 2000 caracteres
        for (int i = 0; i < response.length(); i += Message.MAX_CONTENT_LENGTH) {
            int end = Math.min(response.length(), i + Message.MAX_CONTENT_LENGTH);
            event.getChannel().sendMessage(response.substring(i, end)).queue();
        }
    }
}
