package lk.ousl.luxeretail.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderRepository repository;

    @MockitoBean
    private OrderQueueService queueService;

    @Test
    void placeOrderReturns202AndEnqueues() throws Exception {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SALE-001\",\"quantity\":2,\"customerEmail\":\"buyer@example.com\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("PENDING"));
        verify(queueService).enqueue(any());
    }

    @Test
    void getOrderReturnsStatus() throws Exception {
        OrderRecord order = new OrderRecord("ord-1", "SALE-001", 1, "buyer@example.com");
        order.setStatus(OrderRecord.Status.CONFIRMED);
        when(repository.findById("ord-1")).thenReturn(Optional.of(order));
        mockMvc.perform(get("/api/orders/ord-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void invalidEmailReturns400() throws Exception {
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SALE-001\",\"quantity\":1,\"customerEmail\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getMissingOrderReturns404() throws Exception {
        when(repository.findById("nope")).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/orders/nope")).andExpect(status().isNotFound());
    }

    @Test
    void listReturnsAllOrders() throws Exception {
        when(repository.findAll()).thenReturn(java.util.List.of(
                new OrderRecord("ord-1", "SALE-001", 1, "buyer@example.com"),
                new OrderRecord("ord-2", "SALE-002", 2, "buyer@example.com")));
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void zeroQuantityReturns400() throws Exception {
        mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"SALE-001\",\"quantity\":0,\"customerEmail\":\"buyer@example.com\"}"))
                .andExpect(status().isBadRequest());
    }
}
