package casedesk.calendar;

import java.time.LocalDate;

/** What the calendar service answers about one date. */
public record CalendarDay(LocalDate date, boolean businessDay, LocalDate nextBusinessDay) {
}
