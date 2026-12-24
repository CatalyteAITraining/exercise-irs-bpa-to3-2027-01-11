package casedesk.calendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/** The calendar service is not ours, so a stand-in takes its place here. */
class LastDayServiceTests {

    private final CalendarClient calendar =
        mock(CalendarClient.class);
    private final LastDayService service =
        new LastDayService(calendar);

    @Test
    void movesADayOffToTheNextBusinessDay() {
        LocalDate saturday = LocalDate.parse("2023-04-15");
        LocalDate tuesday = LocalDate.parse("2023-04-18");

        when(calendar.ask(saturday)).thenReturn(
            new CalendarDay(
                saturday, false, tuesday));

        assertEquals(new LastDayView(saturday, tuesday, true), service.lastDay(saturday));
        verify(calendar).ask(saturday);
    }

    @Test
    void givesNoDayWhenTheCalendarDoesNotAnswer() {
        LocalDate date =
            LocalDate.parse("2020-04-15");
        // Your turn: one line

        assertThrows(
            CalendarTimeoutException.class,
            () -> service.lastDay(date));
    }
}
