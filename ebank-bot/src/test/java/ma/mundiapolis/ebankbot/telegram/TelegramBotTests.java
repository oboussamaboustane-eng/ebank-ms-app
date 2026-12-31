package ma.mundiapolis.ebankbot.telegram;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TelegramBotTests {

    @Test
    void convertsBoldAndLists() {
        assertEquals("• <b>Oussama</b>\n  • 1 &lt; 2 &amp; <b>Imane</b>",
                TelegramBot.toHtml("- **Oussama**\n  * 1 < 2 & **Imane**"));
    }

    @Test
    void convertsTables() {
        assertEquals("ID | Nom\n1 | Oussama\n2 | Imane",
                TelegramBot.toHtml("| ID | Nom |\n|:---|:---|\n| 1 | Oussama |\n| 2 | Imane |"));
    }

    @Test
    void convertsTitles() {
        assertEquals("<b>Clients</b>\n\nTexte simple - 1 * 2",
                TelegramBot.toHtml("### Clients\n\nTexte simple - 1 * 2"));
    }
}
