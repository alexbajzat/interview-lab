package shop;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeoutException;

@Service
public class RefundDispatcher {
    private final Refunds refunds;
    private final CardGateway gateway;

    RefundDispatcher(Refunds refunds, CardGateway gateway) {
        this.refunds = refunds;
        this.gateway = gateway;
    }

    @Transactional
    public int dispatch() {
        var pending = refunds.findFirst50ByStateOrderById(Refund.State.PENDING);
        try (var workers = Executors.newFixedThreadPool(4)) {
            var results = pending.stream()
                    .map(item -> CompletableFuture.supplyAsync(() -> send(item), workers))
                    .toList();
            return results.stream().mapToInt(CompletableFuture::join).sum();
        }
    }

    private int send(Refund item) {
        try {
            item.receipt = gateway.refund(item.charge, item.cents, UUID.randomUUID());
            item.state = Refund.State.SENT;
            return 1;
        } catch (CardGateway.Declined | TimeoutException ex) {
            item.state = Refund.State.DECLINED;
            return 0;
        }
    }
}
