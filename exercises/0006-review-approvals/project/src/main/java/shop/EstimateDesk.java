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
}
