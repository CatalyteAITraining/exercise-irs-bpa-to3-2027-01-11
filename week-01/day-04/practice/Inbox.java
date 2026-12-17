import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The returns received so far. Callers read them; only receive adds one. */
class Inbox {
    private final List<TaxReturn> received = new ArrayList<>();

    void receive(TaxReturn r) {
        received.add(r);
    }

    /** A snapshot: later returns don't show in it. */
    List<TaxReturn> getSnapshot() {
        return List.copyOf(received);
    }

    /** A read-only view: later returns show in it. */
    List<TaxReturn> getView() {
        return Collections.unmodifiableList(received);
    }
}
