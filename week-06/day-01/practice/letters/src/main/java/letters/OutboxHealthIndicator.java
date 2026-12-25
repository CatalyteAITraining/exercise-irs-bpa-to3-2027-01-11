package letters;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/** Adds a part named "outbox" to the service's health. For a database, Spring Boot brings such a part itself: "db". */
@Component
public class OutboxHealthIndicator implements HealthIndicator {

    private final Outbox outbox;

    public OutboxHealthIndicator(Outbox outbox) {
        this.outbox = outbox;
    }

    @Override
    public Health health() {
        return outbox.isThere() ? Health.up().build() : Health.down().build();
    }
}
