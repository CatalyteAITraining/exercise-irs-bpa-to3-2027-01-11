package phoneduty;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Supplied. Gives a test class its PostgreSQL: write @Import(TestDatabase.class) above the class.
 * It starts one in a container. When CASEDESK_TEST_DB holds the address of an ordinary PostgreSQL database,
 * it uses that one and empties it first.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestDatabase {

    @Bean
    @ServiceConnection
    @ConditionalOnProperty(name = "CASEDESK_TEST_DB", matchIfMissing = true, havingValue = "container")
    PostgreSQLContainer startedForTheTests() {
        return new PostgreSQLContainer("postgres:15-alpine");
    }

    @Bean
    @ConditionalOnProperty("CASEDESK_TEST_DB")
    DynamicPropertyRegistrar ordinaryDatabase(@Value("${CASEDESK_TEST_DB}") String url) {
        String address = url.split("\\?")[0];
        if (!address.endsWith("_test")) {
            throw new IllegalStateException("The tests empty this database, so its name must end in _test.");
        }
        return settings -> {
            settings.add("spring.datasource.url", () -> url);
            settings.add("spring.flyway.clean-disabled", () -> "false");
        };
    }

    @Bean
    @ConditionalOnProperty("CASEDESK_TEST_DB")
    FlywayMigrationStrategy emptyItFirst() {
        return flyway -> {
            flyway.clean();
            flyway.migrate();
        };
    }
}
