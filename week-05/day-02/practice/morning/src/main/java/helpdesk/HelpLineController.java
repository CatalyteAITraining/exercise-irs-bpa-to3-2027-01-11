package helpdesk;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Says whom to call. */
@RestController
public class HelpLineController {

    private static final Logger log = LoggerFactory.getLogger(HelpLineController.class);
    private static final String HELP_LINE = "extension 4410";

    @GetMapping("/api/help-line")
    String helpLine() {
        log.info("The controller was called");
        return "Call " + HELP_LINE + ".\n";
    }
}
