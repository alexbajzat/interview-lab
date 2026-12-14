package lab.orders;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import static lab.orders.OrderApi.*;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final StockRepository stocks;

    public OrderService(OrderRepository orders, StockRepository stocks) {
        this.orders = orders;
        this.stocks = stocks;
    }

    @Transactional
    public ImportResult importOrders(List<Row> rows) {
        int accepted = 0;
        int rejected = 0;
        for (Row row : rows) {
            try {
                importOne(row);
                accepted++;
            } catch (IllegalArgumentException ex) {
                rejected++;
            }
        }
        return new ImportResult(accepted, rejected);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void importOne(Row row) {
        PurchaseOrder order = orders.save(new PurchaseOrder(row.email()));
        for (Line line : row.lines()) {
            Stock stock = stocks.findById(line.sku())
                .orElseThrow(() -> new IllegalArgumentException("Unknown SKU"));
            if (stock.getAvailable() < line.quantity()) {
                throw new IllegalArgumentException("Insufficient stock");
            }
            stock.reserve(line.quantity());
            order.addLine(line.sku(), line.quantity());
        }
    }

    @Transactional(readOnly = true)
    public Page<OrderView> history(int page, int size) {
        return orders.history(PageRequest.of(page, size)).map(OrderView::from);
    }
}
