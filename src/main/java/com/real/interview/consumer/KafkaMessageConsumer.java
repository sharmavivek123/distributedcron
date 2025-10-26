package com.real.interview.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.real.interview.entity.Job;
import com.real.interview.service.JobExecutionService;

/**
 * Kafka Message Consumer
 * Use @KafkaListener annotation to consume messages from Kafka topics.
 * 
 * Example usage:
 * 
 * <pre>
 * {@code
 * @KafkaListener(topics = "my-topic", groupId = "my-group")
 * public void consumeMessage(String message) {
 *     logger.info("Received message: {}", message);
 * }
 * }
 * </pre>
 */
@Component
public class KafkaMessageConsumer {

    private static final Logger logger = LoggerFactory.getLogger(KafkaMessageConsumer.class);

    private final ObjectMapper objectMapper;
    private final JobExecutionService jobExecutionService;

    public KafkaMessageConsumer(ObjectMapper objectMapper, JobExecutionService jobExecutionService) {
        this.objectMapper = objectMapper;
        this.jobExecutionService = jobExecutionService;
    }

    /**
     * Consume job messages from Kafka and execute them
     */
    @KafkaListener(topics = "job-execution-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeJobMessage(@Payload String jobJson,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {
        logger.info("📨 Received job message from Kafka | Topic: {} | Partition: {} | Offset: {}",
                topic, partition, offset);

        try {
            // Parse job from JSON
            Job job = objectMapper.readValue(jobJson, Job.class);

            logger.info("🔄 Processing job execution | Job ID: {} | API URL: {} | Method: {} | Schedule: {}",
                    job.getId(), job.getApiUrl(), job.getHttpMethod(), job.getCronSchedule());

            // Execute the job
            jobExecutionService.executeJob(job);

            // Acknowledge the message
            acknowledgment.acknowledge();
            logger.info("✅ Job {} processed and acknowledged successfully", job.getId());

        } catch (Exception e) {
            logger.error("❌ Error processing job message from Kafka | Topic: {} | Partition: {} | Offset: {}",
                    topic, partition, offset, e);
            // Don't acknowledge on error - message will be retried
        }
    }

    /**
     * Example: Consume messages from a specific topic
     * Replace "my-topic" with your actual topic name
     * Replace "my-consumer-group" with your consumer group ID from
     * application.properties
     */
    @KafkaListener(topics = "my-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeMessage(@Payload String message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {
        logger.info("Received message from topic: {}, partition: {}, offset: {}, message: {}",
                topic, partition, offset, message);
        // Process your message here
        acknowledgment.acknowledge();
    }

    /**
     * Example: Consume messages with manual acknowledgment
     * This gives you control over when to commit the offset
     */
    @KafkaListener(topics = "another-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeWithAcknowledgment(@Payload String message,
            Acknowledgment acknowledgment) {
        logger.info("Received message: {}", message);

        try {
            // Process your message here
            // ... your business logic ...

            // Manually acknowledge the message
            acknowledgment.acknowledge();
            logger.info("Message acknowledged successfully");
        } catch (Exception e) {
            logger.error("Error processing message", e);
            // The acknowledgment will not be sent if an exception occurs
        }
    }

    /**
     * Example: Consume messages with key
     */
    @KafkaListener(topics = "keyed-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeWithKey(@Payload String message,
            @Header(KafkaHeaders.RECEIVED_KEY) String key,
            Acknowledgment acknowledgment) {
        logger.info("Received message with key: {} -> message: {}", key, message);
        // Process your message here
        acknowledgment.acknowledge();
    }

    /**
     * Multiple Kafka listeners can listen to different topics
     * Each listener runs in a separate thread
     */
    @KafkaListener(topics = "merchant-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeMerchantMessage(@Payload String message, Acknowledgment acknowledgment) {
        logger.info("Processing merchant message: {}", message);
        // Process merchant-specific logic here
        acknowledgment.acknowledge();
    }
}
