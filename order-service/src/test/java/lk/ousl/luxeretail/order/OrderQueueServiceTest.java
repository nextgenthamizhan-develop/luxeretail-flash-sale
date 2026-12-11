package lk.ousl.luxeretail.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OrderQueueServiceTest {

    private MockRestServiceServer server;
    private SqsClient sqsClient;
    private OrderRepository repository;
    private OrderQueueService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://inventory.test");
        server = MockRestServiceServer.bindTo(builder).build();
        sqsClient = mock(SqsClient.class);
        repository = mock(OrderRepository.class);
        service = new OrderQueueService(sqsClient, repository, builder.build(),
                "https://sqs.ap-southeast-2.amazonaws.com/123/luxeretail-orders");
    }

    private OrderRecord pendingOrder() {
        return new OrderRecord("ord-1", "SALE-001", 2, "buyer@example.com");
    }

    @Test
    void enqueueSendsOrderIdToQueue() {
        service.enqueue(pendingOrder());
        verify(sqsClient).sendMessage(any(Consumer.class));
    }

    @Test
    void successfulReserveConfirmsOrder() {
        OrderRecord order = pendingOrder();
        when(repository.findById("ord-1")).thenReturn(Optional.of(order));
        server.expect(requestTo("http://inventory.test/api/inventory/SALE-001/reserve"))
                .andRespond(withSuccess());
        service.processOrder("ord-1");
        assertEquals(OrderRecord.Status.CONFIRMED, order.getStatus());
        verify(repository).save(order);
        server.verify();
    }

    @Test
    void conflictRejectsOrder() {
        OrderRecord order = pendingOrder();
        when(repository.findById("ord-1")).thenReturn(Optional.of(order));
        server.expect(requestTo("http://inventory.test/api/inventory/SALE-001/reserve"))
                .andRespond(withStatus(HttpStatus.CONFLICT));
        service.processOrder("ord-1");
        assertEquals(OrderRecord.Status.REJECTED, order.getStatus());
    }

    @Test
    void serverErrorKeepsOrderPending() {
        OrderRecord order = pendingOrder();
        when(repository.findById("ord-1")).thenReturn(Optional.of(order));
        server.expect(requestTo("http://inventory.test/api/inventory/SALE-001/reserve"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
        service.processOrder("ord-1");
        assertEquals(OrderRecord.Status.PENDING, order.getStatus());
    }

    @Test
    void alreadyConfirmedOrderIsSkipped() {
        OrderRecord order = pendingOrder();
        order.setStatus(OrderRecord.Status.CONFIRMED);
        when(repository.findById("ord-1")).thenReturn(Optional.of(order));
        service.processOrder("ord-1");
        assertEquals(OrderRecord.Status.CONFIRMED, order.getStatus());
    }

    @Test
    void missingOrderIsIgnored() {
        when(repository.findById("nope")).thenReturn(Optional.empty());
        service.processOrder("nope");
    }

    @Test
    void processQueueProcessesAndDeletesMessages() {
        OrderRecord order = pendingOrder();
        when(repository.findById("ord-1")).thenReturn(Optional.of(order));
        server.expect(requestTo("http://inventory.test/api/inventory/SALE-001/reserve"))
                .andRespond(withSuccess());
        Message message = Message.builder().body("ord-1").receiptHandle("rh-1").build();
        when(sqsClient.receiveMessage(any(Consumer.class)))
                .thenReturn(ReceiveMessageResponse.builder().messages(List.of(message)).build());
        service.processQueue();
        assertEquals(OrderRecord.Status.CONFIRMED, order.getStatus());
        verify(sqsClient).deleteMessage(any(Consumer.class));
    }
}
