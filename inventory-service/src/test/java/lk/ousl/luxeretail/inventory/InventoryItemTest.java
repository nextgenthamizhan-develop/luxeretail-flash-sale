package lk.ousl.luxeretail.inventory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InventoryItemTest {

    @Test
    void gettersAndSetters() {
        InventoryItem item = new InventoryItem();
        item.setSku("SALE-002");
        item.setName("Flash Watch");
        item.setStock(25);
        assertEquals("SALE-002", item.getSku());
        assertEquals("Flash Watch", item.getName());
        assertEquals(25, item.getStock());
        assertEquals(0L, item.getVersion());
    }

    @Test
    void constructorSetsFields() {
        InventoryItem item = new InventoryItem("SALE-003", "Flash Buds", 7);
        assertEquals("SALE-003", item.getSku());
        assertEquals("Flash Buds", item.getName());
        assertEquals(7, item.getStock());
    }
}
