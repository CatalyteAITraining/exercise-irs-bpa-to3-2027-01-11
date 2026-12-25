package toolshed;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;

/**
 * Supplied. Gives a test class its database: write @Import(TestDatabase.class) above the class.
 * The tests use the database that TOOLSHED_TEST_DB_URL names, never the service's own.
 * They empty it at the start of every run, so its name must end in _test.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestDatabase {

    @Bean
    DynamicPropertyRegistrar testDatabase(@Value("${TOOLSHED_TEST_DB_URL}") String url) {
        if (!url.split("\\?")[0].endsWith("_test")) {
            throw new IllegalStateException("The tests empty the database in TOOLSHED_TEST_DB_URL, so its name must end in _test.");
        }
        return settings -> {
            settings.add("spring.datasource.url", () -> url);
            settings.add("spring.flyway.clean-disabled", () -> "false");
        };
    }

    @Bean
    FlywayMigrationStrategy emptyItFirst() {
        return flyway -> {
            flyway.clean();
            flyway.migrate();
        };
    }
}
