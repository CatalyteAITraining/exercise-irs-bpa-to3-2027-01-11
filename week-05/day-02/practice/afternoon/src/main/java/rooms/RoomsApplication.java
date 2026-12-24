package rooms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

/** The meeting rooms of a made-up office. The service answers the page's requests, and sends the page too. */
@SpringBootApplication
public class RoomsApplication {

    public static void main(String[] args) {
        SpringApplication.run(RoomsApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    void showTheLink() {
        System.out.println("The page: http://localhost:8080/");
    }
}
