package inbox;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ExportGateTest {
    private final ExportGate gate = new ExportGate();

    @Test
    void concurrentRequests() throws Exception {
        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(() -> gate.tryExport(7, () -> {
                started.countDown();
                try {
                    if (!release.await(5, TimeUnit.SECONDS)) {
                        throw new AssertionError("Export timed out");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError(ex);
                }
            }));
            try {
                assertThat(started.await(2, TimeUnit.SECONDS)).isTrue();
                var others = pool.submit(() -> java.util.List.of(
                        gate.tryExport(7, () -> {}),
                        gate.tryExport(8, () -> {}),
                        gate.tryExport(7, () -> {})));
                assertThat(others.get(2, TimeUnit.SECONDS)).containsExactly(false, true, false);
            } finally {
                release.countDown();
            }
            assertThat(first.get(2, TimeUnit.SECONDS)).isTrue();
            assertThat(gate.tryExport(7, () -> {})).isTrue();
        }
    }

    @Test
    void failedExportAllowsRetry() {
        assertThatThrownBy(() -> gate.tryExport(7, () -> {
            throw new IllegalStateException("Export failed");
        })).isInstanceOf(IllegalStateException.class);
        assertThat(gate.tryExport(7, () -> {})).isTrue();
    }
}
