package casedesk.calendar;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** How to reach the calendar service, from "casedesk.calendar" in application.yml. */
@ConfigurationProperties("casedesk.calendar")
public record CalendarSettings(String url, Duration connectTimeout, Duration readTimeout) {
}
