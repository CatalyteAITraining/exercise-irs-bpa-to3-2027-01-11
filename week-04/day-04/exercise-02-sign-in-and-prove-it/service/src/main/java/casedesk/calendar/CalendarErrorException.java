package casedesk.calendar;

/** The calendar service answered with an error. */
public class CalendarErrorException extends RuntimeException {

    public CalendarErrorException(int status) {
        super("The calendar service answered " + status + ".");
    }
}
