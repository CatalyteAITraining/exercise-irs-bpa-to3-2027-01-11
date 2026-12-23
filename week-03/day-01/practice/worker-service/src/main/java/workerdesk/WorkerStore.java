package workerdesk;

import java.util.Optional;

public interface WorkerStore {

    Optional<WorkerView> find(String workerNo);

    WorkerView save(WorkerView worker);
}
