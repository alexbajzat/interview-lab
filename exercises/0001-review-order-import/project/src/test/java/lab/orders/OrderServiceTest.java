package lab.orders;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static lab.orders.OrderApi.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderServiceTest {
    @Autowired OrderService service;
    @Autowired StockRepository stocks;
    @Autowired OrderRepository orders;

    @BeforeEach
    void seed() { stocks.save(new Stock("COFFEE", 10)); }

    @Test
    void importsAnOrder() {
        ImportResult result = service.importOrders(List.of(
            new Row("buyer@example.test", List.of(new Line("COFFEE", 2)))));
        assertThat(result).isEqualTo(new ImportResult(1, 0));
        assertThat(orders.count()).isEqualTo(1);
        assertThat(stocks.findById("COFFEE").orElseThrow().getAvailable()).isEqualTo(8);
    }

    @Test
    void reportsRejectedRows() {
        ImportResult result = service.importOrders(List.of(
            new Row("buyer@example.test", List.of(new Line("MISSING", 2)))));
        assertThat(result).isEqualTo(new ImportResult(0, 1));
    }

    @Test
    void historyContainsLines() {
        service.importOrders(List.of(
            new Row("buyer@example.test", List.of(new Line("COFFEE", 2)))));
        var page = service.history(0, 25);
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().getFirst().lines()).containsExactly(new Line("COFFEE", 2));
    }
}
