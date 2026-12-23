package casedesk.calendar;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** How to reach the calendar service, from "casedesk.calendar" in application.yml. */
@ConfigurationProperties("casedesk.calendar")
public record CalendarSettings(String url) {
}
