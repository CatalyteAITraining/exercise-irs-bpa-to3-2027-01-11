package casedesk.calendar;

import java.time.LocalDate;

/** The last day to pay a tax due on dueOn. It moved when dueOn was a day off. */
public record LastDayView(LocalDate dueOn, LocalDate lastDay, boolean moved) {
}
