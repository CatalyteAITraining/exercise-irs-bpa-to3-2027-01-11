package workerdesk;

import org.springframework.stereotype.Service;

@Service
public class WorkerService {
    private final WorkerStore store;

    public WorkerService(
            WorkerStore store) {
        this.store = store;
    }

    public WorkerView find(String workerNo) {
        return store.find(workerNo)
                .orElseThrow(() ->
                        new WorkerNotFoundException(
                                workerNo));
    }

    public WorkerView add(WorkerView worker) {
        return store.save(worker);
    }
}
