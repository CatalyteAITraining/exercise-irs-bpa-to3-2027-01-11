package practice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts, lets Flyway bring the database up to date, and stops. */
@SpringBootApplication
public class Migrations {

    public static void main(String[] args) {
        SpringApplication.run(Migrations.class, args);
    }
}
