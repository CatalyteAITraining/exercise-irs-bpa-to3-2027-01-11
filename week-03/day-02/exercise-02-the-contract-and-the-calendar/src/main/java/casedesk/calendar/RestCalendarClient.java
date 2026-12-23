package casedesk.calendar;

import java.time.LocalDate;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Asks the calendar service over HTTP. */
@Component
public class RestCalendarClient implements CalendarClient {

    private final RestClient http;

    public RestCalendarClient(RestClient.Builder builder, CalendarSettings settings) {
        SimpleClientHttpRequestFactory connections = new SimpleClientHttpRequestFactory();
        this.http = builder.baseUrl(settings.url()).requestFactory(connections).build();
    }

    @Override
    public CalendarDay ask(LocalDate date) {
        return http.get()
                .uri("/days/{date}", date)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, answer) -> {
                    throw new CalendarErrorException(answer.getStatusCode().value());
                })
                .body(CalendarDay.class);
    }
}
