package org.glsid.creditrequestservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares the Kafka topics used by the credit request event-driven workflow.
 */
@Configuration
public class KafkaTopicConfig {

    /**
     * Topic receiving newly created credit request events.
     *
     * @return Topic definition with one partition and one replica.
     */
    @Bean
    public NewTopic creditRequestCreatedTopic() {
        return new NewTopic("credit-request-created-topic", 1, (short) 1);
    }

    /**
     * Topic receiving advisor decision events.
     *
     * @return Topic definition with one partition and one replica.
     */
    @Bean
    public NewTopic creditRequestDecidedTopic() {
        return new NewTopic("credit-request-decided-topic", 1, (short) 1);
    }
}
