package inbox;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LimitPolicy {
    private final int maximum;

    public LimitPolicy(@Value("${inbox.max-size:100}") int maximum) {
        this.maximum = maximum;
    }

    public void check(int size) {
        if (size < 1 || size > maximum) {
            throw new InvalidSize();
        }
    }

    static class InvalidSize extends RuntimeException {}
}
