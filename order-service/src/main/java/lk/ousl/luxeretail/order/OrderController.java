package lk.ousl.luxeretail.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository repository;
    private final OrderQueueService queueService;

    public OrderController(OrderRepository repository, OrderQueueService queueService) {
        this.repository = repository;
        this.queueService = queueService;
    }

    public record PlaceOrderRequest(@NotBlank String sku, @Min(1) int quantity, @Email @NotBlank String customerEmail) {
    }

    /**
     * Accepts the order, stores it as PENDING and enqueues it on SQS.
     * Returns 202 immediately so checkout traffic spikes lengthen the
     * queue instead of overloading the database.
     */
    @PostMapping
    public ResponseEntity<OrderRecord> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        OrderRecord order = new OrderRecord(UUID.randomUUID().toString(), request.sku(), request.quantity(), request.customerEmail());
        repository.save(order);
        queueService.enqueue(order);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(order);
    }

    @GetMapping("/{id}")
    public OrderRecord get(@PathVariable String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));
    }

    @GetMapping
    public List<OrderRecord> list() {
        return repository.findAll();
    }
}
