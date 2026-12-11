package lk.ousl.luxeretail.inventory;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventoryRepository repository;

    @Test
    void createItemReturns201() throws Exception {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        mockMvc.perform(post("/api/inventory").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SALE-001\",\"name\":\"Flash Phone\",\"stock\":100}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stock").value(100));
    }

    @Test
    void reserveDecrementsStock() throws Exception {
        InventoryItem item = new InventoryItem("SALE-001", "Flash Phone", 10);
        when(repository.findById("SALE-001")).thenReturn(Optional.of(item));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        mockMvc.perform(post("/api/inventory/SALE-001/reserve").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(7));
    }

    @Test
    void reserveBeyondStockReturns409() throws Exception {
        InventoryItem item = new InventoryItem("SALE-001", "Flash Phone", 2);
        when(repository.findById("SALE-001")).thenReturn(Optional.of(item));
        mockMvc.perform(post("/api/inventory/SALE-001/reserve").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":5}"))
                .andExpect(status().isConflict());
    }

    @Test
    void getMissingSkuReturns404() throws Exception {
        when(repository.findById("NOPE")).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/inventory/NOPE")).andExpect(status().isNotFound());
    }
}
