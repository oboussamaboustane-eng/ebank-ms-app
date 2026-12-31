package ma.mundiapolis.ebankbot.controllers;

import ma.mundiapolis.ebankbot.agents.EBankAiAgent;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatBotController {

    private static final String TEXT_UTF8 = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8";

    private final EBankAiAgent agent;

    public ChatBotController(EBankAiAgent agent) {
        this.agent = agent;
    }

    @GetMapping(value = "/chat", produces = TEXT_UTF8)
    public String chat(@RequestParam(defaultValue = "Bonjour") String query,
                       @RequestParam(defaultValue = "web") String conversationId) {
        return agent.chat(new Prompt(query), conversationId);
    }
}
