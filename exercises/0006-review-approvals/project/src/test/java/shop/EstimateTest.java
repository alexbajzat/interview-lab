package shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class EstimateTest {
    @Autowired Estimates estimates;
    @Autowired EstimateDesk desk;

    @Test
    void editPublishesANewRevision() {
        Estimate before = estimates.save(new Estimate(1, new BigDecimal("72.00")));
        desk.reprice(1, new BigDecimal("84.00"));
        Estimate after = estimates.findById(1L).orElseThrow();
        assertThat(after.revision).isEqualTo(before.revision + 1);
        assertThat(after.price).isEqualByComparingTo("84.00");
    }

    @Test
    void authorizedPriceIsFinal() {
        Estimate locked = new Estimate(2, BigDecimal.TEN);
        locked.approved = true;
        estimates.save(locked);
        assertThatIllegalStateException().isThrownBy(() -> desk.reprice(2, BigDecimal.ONE));
        assertThat(estimates.findById(2L).orElseThrow().price).isEqualByComparingTo("10");
    }

    @Test
    void acceptsQuotedPrice() {
        Estimate quote = estimates.save(new Estimate(3, new BigDecimal("84.00")));
        var link = new EstimateDesk.Link(3, quote.revision, quote.price);
        var receipt = desk.approve(link);
        assertThat(receipt.price()).isEqualByComparingTo("84.00");
        assertThat(estimates.findById(3L).orElseThrow().approved).isTrue();
        assertThatThrownBy(() -> desk.approve(link)).isInstanceOf(EstimateDesk.ApprovalConflict.class);
    }

    @Test
    void rejectsSupersededLink() {
        Estimate quote = estimates.save(new Estimate(4, new BigDecimal("84.00")));
        var link = new EstimateDesk.Link(4, quote.revision, quote.price);
        desk.reprice(4, new BigDecimal("90.00"));
        assertThatThrownBy(() -> desk.approve(link)).isInstanceOf(EstimateDesk.ApprovalConflict.class);
    }
}
