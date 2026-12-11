package lk.ousl.luxeretail.order;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

@Configuration
public class SqsConfig {

    @Bean
    public SqsClient sqsClient(@Value("${AWS_REGION:ap-southeast-2}") String region) {
        return SqsClient.builder().region(Region.of(region)).build();
    }
}
