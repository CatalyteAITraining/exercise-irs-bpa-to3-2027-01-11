package casedesk.calendar;

/** The calendar service did not answer in time, or could not be reached. */
public class CalendarTimeoutException extends RuntimeException {

    public CalendarTimeoutException() {
        super("The calendar service did not answer.");
    }
}
