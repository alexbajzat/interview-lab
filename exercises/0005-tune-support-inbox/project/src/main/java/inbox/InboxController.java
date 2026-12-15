package inbox;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/queues/{queueId}")
public class InboxController {
    private final Inbox inbox;
    private final LimitPolicy policy = new LimitPolicy(100);

    public InboxController(Inbox inbox) {
        this.inbox = inbox;
    }

    @GetMapping("/tickets")
    public List<Inbox.Row> list(@PathVariable long queueId, @RequestParam LocalDate day,
                                @RequestParam int size) {
        policy.check(size);
        return inbox.newest(queueId, day, size);
    }
}

@RestControllerAdvice
class InboxErrors {
    @ExceptionHandler(LimitPolicy.InvalidSize.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, String> invalidSize() {
        return Map.of("code", "INVALID_SIZE");
    }
}
