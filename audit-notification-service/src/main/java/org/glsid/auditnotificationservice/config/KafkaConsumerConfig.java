package org.glsid.auditnotificationservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * Enables Kafka listener infrastructure for the audit and notification consumers.
 * Consumer connectivity and JSON deserialization are supplied through application configuration.
 */
@Configuration
@EnableKafka
public class KafkaConsumerConfig {
}
