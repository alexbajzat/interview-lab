package shop;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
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

    @TestConfiguration
    static class Provider {
        @Bean
        CardGateway gateway() {
            return (charge, cents, key) -> {
                if (charge == 100) {
                    throw new CardGateway.Declined();
                }
                return "ack-" + charge;
            };
        }
    }

    @Autowired RefundDispatcher dispatcher;

    @Test
    void storesTheProviderReceiptAndSkipsTerminalItems() {
        refunds.deleteAll();
        long first = desk.request(99, 500);
        long second = desk.request(100, 750);
        assertThat(dispatcher.dispatch()).isEqualTo(1);
        assertThat(refunds.findById(first).orElseThrow().receipt).isEqualTo("ack-99");
        assertThat(refunds.findById(second).orElseThrow().state).isEqualTo(Refund.State.DECLINED);
        assertThat(dispatcher.dispatch()).isZero();
    }
}
