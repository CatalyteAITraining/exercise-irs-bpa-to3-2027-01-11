package notes;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** The last day to pay after a letter of this date: 21 days later. The rule is made up for this practice. */
@RestController
public class LastDayController {

    private static final Logger log = LoggerFactory.getLogger(LastDayController.class);

    /** The answer. */
    public record LastDay(LocalDate letterOf, LocalDate lastDay) {
    }

    @GetMapping("/api/last-days/{date}")
    LastDay lastDay(@PathVariable LocalDate date) {
        log.info("The controller was called for {}", date);
        return new LastDay(date, date.plusDays(21));
    }
}
