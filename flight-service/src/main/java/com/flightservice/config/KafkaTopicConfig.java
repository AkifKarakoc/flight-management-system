package com.flightservice.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.CreateTopicsResult;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaAdmin;

import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * Kafka Topic Auto-Creator - Single File Solution
 *
 * Bu dosya eklendikten sonra topic'leri manuel oluşturmana gerek yok!
 * Spring Boot başlarken otomatik oluşturur.
 *
 * @author FMS Team
 * @version 1.0.0
 */
@Configuration
@Slf4j
public class KafkaTopicConfig {

    @Value("${kafka.topics.flight-events:flight.events}")
    private String flightEventsTopic;

    @Value("${kafka.topics.reference-events:reference.events}")
    private String referenceEventsTopic;

    private final KafkaAdmin kafkaAdmin;

    public KafkaTopicConfig(KafkaAdmin kafkaAdmin) {
        this.kafkaAdmin = kafkaAdmin;
    }

    /**
     * Application başlarken topic'leri otomatik oluşturur
     */
    @PostConstruct
    public void createTopics() {
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {

            // Topic'leri tanımla
            NewTopic flightTopic = new NewTopic(flightEventsTopic, 3, (short) 1);
            NewTopic referenceTopic = new NewTopic(referenceEventsTopic, 3, (short) 1);

            // Topic'leri oluştur
            CreateTopicsResult result = adminClient.createTopics(Arrays.asList(flightTopic, referenceTopic));

            // Tamamlanmasını bekle
            result.all().get(10, TimeUnit.SECONDS);

            log.info("✅ Successfully created Kafka topics: {}, {}", flightEventsTopic, referenceEventsTopic);

        } catch (Exception e) {
            if (e.getMessage().contains("already exists")) {
                log.info("ℹ️ Kafka topics already exist - continuing normally");
            } else {
                log.warn("⚠️ Failed to create Kafka topics (might be created already): {}", e.getMessage());
            }
            // Don't throw - let application start anyway
        }
    }
}