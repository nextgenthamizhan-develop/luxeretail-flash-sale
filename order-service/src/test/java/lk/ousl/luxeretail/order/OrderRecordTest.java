package lk.ousl.luxeretail.order;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderRecordTest {

    @Test
    void newOrderStartsPending() {
        OrderRecord order = new OrderRecord("ord-9", "SALE-001", 3, "buyer@example.com");
        assertEquals(OrderRecord.Status.PENDING, order.getStatus());
        assertEquals("ord-9", order.getId());
        assertEquals("SALE-001", order.getSku());
        assertEquals(3, order.getQuantity());
        assertEquals("buyer@example.com", order.getCustomerEmail());
    }

    @Test
    void settersUpdateFields() {
        OrderRecord order = new OrderRecord();
        order.setId("ord-10");
        order.setSku("SALE-002");
        order.setQuantity(5);
        order.setCustomerEmail("a@b.com");
        order.setStatus(OrderRecord.Status.REJECTED);
        assertEquals("ord-10", order.getId());
        assertEquals("SALE-002", order.getSku());
        assertEquals(5, order.getQuantity());
        assertEquals("a@b.com", order.getCustomerEmail());
        assertEquals(OrderRecord.Status.REJECTED, order.getStatus());
    }
}
