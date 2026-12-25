package helpdesk;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Keeps the calls. It takes a call only for an extension that the phone directory has. */
@Component
public class CallBook {

    private static final Logger log = LoggerFactory.getLogger(CallBook.class);
    private static final Set<Integer> DIRECTORY = Set.of(4410, 5521, 6632);

    private final List<Call> calls = new CopyOnWriteArrayList<>();

    public void add(Call call) {
        log.info("Asking the phone directory");
        waitForTheDirectory();
        log.info("The phone directory answered");
        if (!DIRECTORY.contains(call.extension())) {
            throw new UnknownExtensionException();
        }
        calls.add(call);
        log.info("Written into the call book");
    }

    /** The phone directory is an old system, and it takes its time. */
    private static void waitForTheDirectory() {
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
