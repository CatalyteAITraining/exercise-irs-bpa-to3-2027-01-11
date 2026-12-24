package workerdesk;

import java.util.List;

/** The desk's made-up case workers. */
public class SampleWorkers {

    public static List<WorkerView> all() {
        return List.of(
                new WorkerView("W07", "Robin Vale", "Dayton"),
                new WorkerView("W12", "Kim Doyle", "Toledo"),
                new WorkerView("W15", "Sam Akers", "Akron"));
    }
}
