package ma.mundiapolis.ebankbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class EBankAiAgent {

    private static final String SYSTEM_PROMPT = """
            Tu es un assistant bancaire. Tu réponds uniquement aux questions sur les clients
            et les comptes bancaires, en utilisant les outils mis à ta disposition.
            N'invente jamais de données : si les outils ne donnent pas la réponse,
            ou si la question est hors de ce domaine, réponds "Je ne sais pas".
            Tu peux répondre aux salutations et te souvenir du nom de l'utilisateur.
            Avant de créer un client ou un compte, vérifie que tu as toutes les informations.
            Réponds dans la langue de l'utilisateur, au format Markdown.
            """;

    private final ChatClient chatClient;

    public EBankAiAgent(ChatClient.Builder builder, ChatMemory chatMemory, ToolCallbackProvider tools) {
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(tools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    // Un conversationId par utilisateur : chacun garde sa propre memoire
    public String chat(Prompt prompt, String conversationId) {
        return chatClient.prompt(prompt)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    // Meme chose, mais la reponse arrive morceau par morceau
    public Flux<String> chatStream(Prompt prompt, String conversationId) {
        return chatClient.prompt(prompt)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content();
    }
}
