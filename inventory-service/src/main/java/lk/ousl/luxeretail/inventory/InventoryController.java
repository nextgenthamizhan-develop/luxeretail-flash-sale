package lk.ousl.luxeretail.inventory;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryRepository repository;

    public InventoryController(InventoryRepository repository) {
        this.repository = repository;
    }

    public record CreateItemRequest(@NotBlank String sku, @NotBlank String name, @Min(0) int stock) {
    }

    public record ReserveRequest(@Min(1) int quantity) {
    }

    @PostMapping
    public ResponseEntity<InventoryItem> create(@Valid @RequestBody CreateItemRequest request) {
        InventoryItem item = new InventoryItem(request.sku(), request.name(), request.stock());
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(item));
    }

    @GetMapping
    public List<InventoryItem> list() {
        return repository.findAll();
    }

    @GetMapping("/{sku}")
    public InventoryItem get(@PathVariable String sku) {
        return repository.findById(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "SKU not found: " + sku));
    }

    /**
     * Atomically reserves stock for a flash-sale order. Returns 409 when
     * stock is insufficient so the order service can reject the order
     * instead of overselling.
     */
    @PostMapping("/{sku}/reserve")
    @Transactional
    public InventoryItem reserve(@PathVariable String sku, @Valid @RequestBody ReserveRequest request) {
        InventoryItem item = get(sku);
        if (item.getStock() < request.quantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Insufficient stock for " + sku + ": have " + item.getStock() + ", need " + request.quantity());
        }
        item.setStock(item.getStock() - request.quantity());
        return repository.save(item);
    }
}
