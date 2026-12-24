package workerdesk;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryWorkerStore
        implements WorkerStore {

    private final Map<String, WorkerView> workers = new HashMap<>();

    public InMemoryWorkerStore(
            WorkerDeskSettings settings) {
        if (settings.sampleWorkers()) {
            SampleWorkers.all()
                    .forEach(this::save);
        }
    }

    @Override
    public synchronized Optional<WorkerView>
            find(String workerNo) {
        return Optional.ofNullable(
                workers.get(workerNo));
    }

    @Override
    public synchronized WorkerView save(
            WorkerView worker) {
        workers.put(worker.workerNo(), worker);
        return worker;
    }
}
