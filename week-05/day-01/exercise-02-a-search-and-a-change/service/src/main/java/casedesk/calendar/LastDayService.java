package casedesk.calendar;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

/** Tax due on a day off may be paid on the next business day. */
@Service
public class LastDayService {

    private final CalendarClient calendar;

    public LastDayService(CalendarClient calendar) {
        this.calendar = calendar;
    }

    public LastDayView lastDay(LocalDate dueOn) {
        CalendarDay day = calendar.ask(dueOn);
        return new LastDayView(dueOn, day.nextBusinessDay(), !day.businessDay());
    }
}
