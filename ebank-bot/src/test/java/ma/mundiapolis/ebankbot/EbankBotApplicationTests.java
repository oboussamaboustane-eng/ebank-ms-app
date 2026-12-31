package ma.mundiapolis.ebankbot;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootTest(properties = {
        "spring.ai.openai.api-key=test",
        "spring.ai.mcp.client.enabled=false",
        "eureka.client.enabled=false"
})
class EbankBotApplicationTests {

    // Pas de serveurs MCP pendant les tests : aucun outil distant
    @TestConfiguration
    static class NoTools {
        @Bean
        ToolCallbackProvider toolCallbackProvider() {
            return ToolCallbackProvider.from();
        }
    }

    @Test
    void contextLoads() {
    }
}
