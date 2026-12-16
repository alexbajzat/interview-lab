package shop;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class EstimateDesk {
    private final Estimates estimates;

    EstimateDesk(Estimates estimates) {
        this.estimates = estimates;
    }

    @Transactional
    public void reprice(long id, BigDecimal price) {
        Estimate estimate = estimates.findById(id).orElseThrow();
        if (estimate.approved) {
            throw new IllegalStateException("Work already authorized");
        }
        estimate.price = price;
    }

    public record Link(long estimateId, long revision, BigDecimal amount) {}
    public record Receipt(long revision, BigDecimal price, boolean approved) {}

    public static class ApprovalConflict extends RuntimeException {
        ApprovalConflict(long id) {
            super("Refresh estimate " + id);
        }
    }

    @Transactional
    public Receipt approve(Link link) {
        Estimate quote = estimates.findById(link.estimateId()).orElseThrow();
        if (quote.revision != link.revision() || !quote.price.equals(link.amount())) {
            throw new ApprovalConflict(quote.id);
        }

        if (estimates.authorize(quote.id) == 0) {
            throw new ApprovalConflict(quote.id);
        }

        Estimate saved = estimates.findById(quote.id).orElseThrow();
        return new Receipt(saved.revision, saved.price, saved.approved);
    }
}
