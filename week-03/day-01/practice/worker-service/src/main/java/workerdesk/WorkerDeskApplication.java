package workerdesk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class WorkerDeskApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkerDeskApplication.class, args);
    }
}
