package com.real.interview.producer;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

/**
 * Kafka Message Producer Service
 * Use this service to send messages to Kafka topics.
 * 
 * Example usage:
 * 
 * <pre>
 * {@code
 * @Autowired
 * private KafkaMessageProducer kafkaProducer;
 * 
 * // Send a simple message
 * kafkaProducer.sendMessage("my-topic", "key", "Hello, Kafka!");
 * 
 * // Send a message and handle the result
 * kafkaProducer.sendMessage("my-topic", "key", "message")
 *         .thenAccept(result -> {
 *             logger.info("Message sent successfully");
 *         })
 *         .exceptionally(exception -> {
 *             logger.error("Failed to send message", exception);
 *             return null;
 *         });
 * }
 * </pre>
 */
@Component
public class KafkaMessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(KafkaMessageProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaMessageProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Send a message to a Kafka topic
     * 
     * @param topic   The topic to send the message to
     * @param key     The key for the message (can be null)
     * @param message The message payload
     * @return CompletableFuture that completes when the message is sent
     */
    public CompletableFuture<SendResult<String, String>> sendMessage(String topic, String key, String message) {
        logger.info("Sending message to topic: {}, key: {}, message: {}", topic, key, message);
        return kafkaTemplate.send(topic, key, message);
    }

    /**
     * Send a message to a Kafka topic without a key
     * 
     * @param topic   The topic to send the message to
     * @param message The message payload
     * @return CompletableFuture that completes when the message is sent
     */
    public CompletableFuture<SendResult<String, String>> sendMessage(String topic, String message) {
        logger.info("Sending message to topic: {}, message: {}", topic, message);
        return kafkaTemplate.send(topic, message);
    }

    /**
     * Send a message to a Kafka topic with a partition number
     * 
     * @param topic     The topic to send the message to
     * @param partition The partition number
     * @param key       The key for the message (can be null)
     * @param message   The message payload
     * @return CompletableFuture that completes when the message is sent
     */
    public CompletableFuture<SendResult<String, String>> sendMessage(String topic, int partition, String key,
            String message) {
        logger.info("Sending message to topic: {}, partition: {}, key: {}, message: {}", topic, partition, key,
                message);
        return kafkaTemplate.send(topic, partition, key, message);
    }
}
