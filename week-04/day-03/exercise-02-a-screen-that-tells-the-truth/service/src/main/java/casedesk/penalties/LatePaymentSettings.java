package casedesk.penalties;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The rates of the late-payment penalty, from "casedesk.late-payment" in application.yml. */
@ConfigurationProperties("casedesk.late-payment")
public record LatePaymentSettings(BigDecimal monthlyRate, BigDecimal maxRate) {
}
