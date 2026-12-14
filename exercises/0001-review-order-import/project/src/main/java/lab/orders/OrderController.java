package lab.orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import static lab.orders.OrderApi.*;

@RestController
@RequestMapping("/orders")
@Validated
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service = service; }

    @PostMapping("/imports")
    public ImportResult importOrders(@Valid @RequestBody ImportRequest request) {
        return service.importOrders(request.rows());
    }

    @GetMapping
    public Page<OrderView> history(@RequestParam(defaultValue = "0") @Min(0) int page,
                                   @RequestParam(defaultValue = "25") @Min(1) @Max(100) int size) {
        return service.history(page, size);
    }
}
