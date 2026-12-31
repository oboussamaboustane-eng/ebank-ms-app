package ma.mundiapolis.ebankbot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.ai.openai.api-key=test",
        "eureka.client.enabled=false"
})
class EbankBotApplicationTests {

    @Test
    void contextLoads() {
    }
}
