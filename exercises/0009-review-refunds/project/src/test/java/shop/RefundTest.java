package shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class RefundTest {
    @Autowired Refunds refunds;
    @Autowired RefundDesk desk;

    @Test
    void twoPartialRefundsCanHaveTheSameAmount() {
        long first = desk.request(83, 400);
        long second = desk.request(83, 400);
        assertThat(first).isNotEqualTo(second);
        assertThat(refunds.findById(first).orElseThrow().state).isEqualTo(Refund.State.PENDING);
    }

    @Test
    void noZeroRefund() {
        assertThatIllegalArgumentException().isThrownBy(() -> desk.request(83, 0));
    }
}
