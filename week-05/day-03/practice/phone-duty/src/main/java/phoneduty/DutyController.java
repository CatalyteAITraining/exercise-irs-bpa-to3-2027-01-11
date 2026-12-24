package phoneduty;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Sets the phone duty of one day. A new duty takes the place of the old one. */
@RestController
public class DutyController {

    private static final Logger log = LoggerFactory.getLogger(DutyController.class);

    private final DutyStore duties;

    public DutyController(DutyStore duties) {
        this.duties = duties;
    }

    @PutMapping("/api/duties/{day}")
    public Duty set(@PathVariable LocalDate day, @RequestBody Duty duty) {
        duties.save(day, duty);
        log.info("Duty saved day={} workerNo={}", day, duty.workerNo());
        return duty;
    }
}
