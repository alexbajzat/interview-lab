package lab.orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public final class OrderApi {
    private OrderApi() {}
    public record Line(@NotBlank String sku, @Positive int quantity) {}
    public record Row(@Email @NotBlank String email,
                      @NotEmpty @Size(max = 20) List<@Valid Line> lines) {}
    public record ImportRequest(@NotEmpty @Size(max = 500) List<@Valid Row> rows) {}
    public record ImportResult(int accepted, int rejected) {}
    public record OrderView(Long id, String email, List<Line> lines) {
        static OrderView from(PurchaseOrder order) {
            return new OrderView(order.getId(), order.getCustomerEmail(),
                order.getLines().stream().map(l -> new Line(l.getSku(), l.getQuantity())).toList());
        }
    }
}
