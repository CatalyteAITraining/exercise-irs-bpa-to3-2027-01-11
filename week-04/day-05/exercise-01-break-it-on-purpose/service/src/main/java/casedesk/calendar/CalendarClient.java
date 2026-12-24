package casedesk.calendar;

import java.time.LocalDate;

/** The one place where our service asks the calendar service. */
public interface CalendarClient {

    CalendarDay ask(LocalDate date);
}
