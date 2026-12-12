package org.glsid.creditrequestservice.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.glsid.creditrequestservice.event.CreditRequestCreatedEvent;
import org.glsid.creditrequestservice.event.CreditRequestDecidedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes credit request domain events to Apache Kafka.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CreditEventProducer {

    private static final String CREATED_TOPIC = "credit-request-created-topic";
    private static final String DECIDED_TOPIC = "credit-request-decided-topic";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publishes a credit request creation event.
     *
     * @param event The created domain event.
     */
    public void sendCreditRequestCreatedEvent(CreditRequestCreatedEvent event) {
        kafkaTemplate.send(CREATED_TOPIC, event.getId(), event);
        log.info("Sent credit request created event with ID: {} to topic: {}", event.getId(), CREATED_TOPIC);
    }

    /**
     * Publishes an advisor decision event.
     *
     * @param event The decided domain event.
     */
    public void sendCreditRequestDecidedEvent(CreditRequestDecidedEvent event) {
        kafkaTemplate.send(DECIDED_TOPIC, event.getId(), event);
        log.info("Sent credit request decided event with status: {} and ID: {} to topic: {}",
                event.getStatus(), event.getId(), DECIDED_TOPIC);
    }
}
