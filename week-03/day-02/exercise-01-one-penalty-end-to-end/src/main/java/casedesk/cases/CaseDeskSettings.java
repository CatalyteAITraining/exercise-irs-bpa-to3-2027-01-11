package casedesk.cases;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The settings under "casedesk" in application.yml. Spring fills sampleCases from sample-cases. */
@ConfigurationProperties("casedesk")
public record CaseDeskSettings(boolean sampleCases) {
}
