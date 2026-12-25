package helpdesk;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Takes the calls, one request for each. */
@RestController
public class CallController {

    private final CallBook book;

    public CallController(CallBook book) {
        this.book = book;
    }

    @PostMapping("/api/calls")
    @ResponseStatus(HttpStatus.CREATED)
    public void take(@RequestBody Call call) {
        book.add(call);
    }
}
