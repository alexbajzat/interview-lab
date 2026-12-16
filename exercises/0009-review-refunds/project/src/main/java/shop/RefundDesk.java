package shop;

import org.springframework.stereotype.Service;

@Service
public class RefundDesk {
    private final Refunds refunds;

    RefundDesk(Refunds refunds) {
        this.refunds = refunds;
    }

    public long request(long charge, long cents) {
        if (cents <= 0) {
            throw new IllegalArgumentException("Expected a positive refund");
        }
        return refunds.save(new Refund(charge, cents)).id;
    }
}
