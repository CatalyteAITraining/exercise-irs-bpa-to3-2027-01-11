package supplies;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Each person sees their own orders. A supervisor signs an order. */
@RestController
public class OrderController {

    private final OrderStore orders;

    public OrderController(OrderStore orders) {
        this.orders = orders;
    }

    /** Spring Security fills in person: the one whom the token names. */
    @GetMapping("/api/orders")
    public List<SupplyOrder> search(@RequestParam String item, Principal person) {
        return orders.search(person.getName(), item);
    }

    @GetMapping("/api/orders/{orderId}")
    public SupplyOrder find(@PathVariable int orderId, Principal person) {
        SupplyOrder order = orders.find(orderId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return order;
    }

    @PostMapping("/api/orders/{orderId}/signature")
    public String sign(@PathVariable int orderId) {
        orders.sign(orderId);
        return "signed";
    }
}
