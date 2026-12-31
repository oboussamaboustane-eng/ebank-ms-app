package ma.mundiapolis.customerservice.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Affiche les parametres recus de config-service
@RestController
public class ConfigRestController {

    @Value("${global.params.p1:non disponible}")
    private String p1;

    @Value("${global.params.p2:non disponible}")
    private String p2;

    @GetMapping("/params")
    public Map<String, String> params() {
        return Map.of(
                "global.params.p1", p1,
                "global.params.p2", p2);
    }
}
