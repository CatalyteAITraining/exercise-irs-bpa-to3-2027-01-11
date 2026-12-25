package letters;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LetterController {

    private static final Logger log = LoggerFactory.getLogger(LetterController.class);

    private final Outbox outbox;
    private final String sender;

    public LetterController(Outbox outbox, @Value("${letters.sender}") String sender) {
        this.outbox = outbox;
        this.sender = sender;
    }

    /** Takes the text of a letter, signs it, and puts it into the outbox. */
    @PostMapping("/api/letters")
    public String write(@RequestBody String text) throws IOException {
        String file = outbox.put(text + "\n\n" + sender + "\n");
        log.debug("Letter written file={}", file);
        return file + " is in the outbox, signed: " + sender + "\n";
    }
}
