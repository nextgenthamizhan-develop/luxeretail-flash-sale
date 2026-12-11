package lk.ousl.luxeretail.order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class OrderRecord {

    public enum Status { PENDING, CONFIRMED, REJECTED }

    @Id
    private String id;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private String customerEmail;

    @Column(nullable = false)
    private Status status;

    public OrderRecord() {
    }

    public OrderRecord(String id, String sku, int quantity, String customerEmail) {
        this.id = id;
        this.sku = sku;
        this.quantity = quantity;
        this.customerEmail = customerEmail;
        this.status = Status.PENDING;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
