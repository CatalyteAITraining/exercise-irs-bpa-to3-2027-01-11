package casedesk.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Says in the terminal where Monday's page is, as a link that you can open from there. */
@Component
class PageAddress {

    private static final Logger log = LoggerFactory.getLogger(PageAddress.class);

    @EventListener(ApplicationReadyEvent.class)
    void show() {
        log.info("Your page: http://localhost:8080/");
    }
}
