package inbox;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Coordinates support agents exporting a queue from this instance. */
@Component
public class ExportGate {
    private final Set<Long> running = ConcurrentHashMap.newKeySet();

    public boolean tryExport(long queueId, Runnable export) {
        try {
            if (!running.add(queueId)) {
                return false;
            }
            export.run();
            return true;
        } finally {
            running.remove(queueId);
        }
    }
}
