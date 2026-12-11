package lk.ousl.luxeretail.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;

import java.util.List;
import java.util.Map;

/**
 * Publishes orders to Amazon SQS and processes them asynchronously:
 * each queued order reserves stock through the Inventory API and is
 * marked CONFIRMED, or REJECTED when stock is insufficient (HTTP 409).
 */
@Service
public class OrderQueueService {

    private static final Logger log = LoggerFactory.getLogger(OrderQueueService.class);

    private final SqsClient sqsClient;
    private final OrderRepository repository;
    private final RestClient inventoryClient;
    private final String queueUrl;

    public OrderQueueService(SqsClient sqsClient,
                             OrderRepository repository,
                             @Value("${luxeretail.inventory-base-url}") String inventoryBaseUrl,
                             @Value("${luxeretail.sqs-queue-url}") String queueUrl) {
        this(sqsClient, repository, RestClient.create(inventoryBaseUrl), queueUrl);
    }

    OrderQueueService(SqsClient sqsClient,
                      OrderRepository repository,
                      RestClient inventoryClient,
                      String queueUrl) {
        this.sqsClient = sqsClient;
        this.repository = repository;
        this.inventoryClient = inventoryClient;
        this.queueUrl = queueUrl;
    }

    public void enqueue(OrderRecord order) {
        sqsClient.sendMessage(b -> b.queueUrl(queueUrl).messageBody(order.getId()));
    }

    @Scheduled(fixedDelay = 5000)
    public void processQueue() {
        List<Message> messages = sqsClient.receiveMessage(b -> b
                .queueUrl(queueUrl)
                .maxNumberOfMessages(5)
                .waitTimeSeconds(2)).messages();
        for (Message message : messages) {
            processOrder(message.body());
            sqsClient.deleteMessage(b -> b.queueUrl(queueUrl).receiptHandle(message.receiptHandle()));
        }
    }

    void processOrder(String orderId) {
        repository.findById(orderId).ifPresent(order -> {
            if (order.getStatus() != OrderRecord.Status.PENDING) {
                return;
            }
            try {
                inventoryClient.post()
                        .uri("/api/inventory/{sku}/reserve", order.getSku())
                        .body(Map.of("quantity", order.getQuantity()))
                        .retrieve()
                        .toBodilessEntity();
                order.setStatus(OrderRecord.Status.CONFIRMED);
            } catch (RestClientResponseException ex) {
                HttpStatusCode status = ex.getStatusCode();
                order.setStatus(status.value() == 409 ? OrderRecord.Status.REJECTED : OrderRecord.Status.PENDING);
                if (status.value() != 409) {
                    log.warn("Inventory reserve failed for order {} with {}", orderId, status);
                }
            }
            repository.save(order);
        });
    }
}
