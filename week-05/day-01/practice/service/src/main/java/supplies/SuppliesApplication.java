package supplies;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** The desk orders its office supplies here. Everything in it is made up. */
@SpringBootApplication
public class SuppliesApplication {

    public static void main(String[] args) {
        SpringApplication.run(SuppliesApplication.class, args);
    }
}
