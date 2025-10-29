package com.real.interview.producer;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(KafkaMessageProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaMessageProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Send a message to Kafka topic
     */
    public void sendMessage(String topic, String key, String message) {
        logger.info("📤 Sending message to topic: {}, key: {}", topic, key);

        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, key, message);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                logger.error("❌ Failed to send message | Topic: {} | Key: {} | Error: {}",
                        topic, key, ex.getMessage(), ex);
            } else {
                logger.info("✅ Message sent | Topic: {} | Partition: {} | Offset: {}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });
    }

    /**
     * Send a message to Kafka topic without a key
     */
    public void sendMessage(String topic, String message) {
        sendMessage(topic, null, message);
    }
}
