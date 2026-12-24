package workerdesk;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workers")
public class WorkerController {

    private final WorkerService service;

    public WorkerController(WorkerService service) {
        this.service = service;
    }

    @GetMapping("/{workerNo}")
    public WorkerView find(
            @PathVariable String workerNo) {
        return service.find(workerNo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkerView add(
            @RequestBody WorkerView worker) {
        return service.add(worker);
    }
}
