package casedesk.calendar;

import java.time.LocalDate;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LastDayController {

    private final LastDayService service;

    public LastDayController(LastDayService service) {
        this.service = service;
    }

    @GetMapping("/api/last-days/{date}")
    public LastDayView lastDay(@PathVariable LocalDate date) {
        return service.lastDay(date);
    }
}
