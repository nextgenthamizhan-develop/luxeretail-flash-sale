package lk.ousl.luxeretail.order;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.sqs.SqsClient;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class SqsConfigTest {

    @Test
    void buildsClientForRegion() {
        try (SqsClient client = new SqsConfig().sqsClient("ap-southeast-2")) {
            assertNotNull(client);
        }
    }
}
