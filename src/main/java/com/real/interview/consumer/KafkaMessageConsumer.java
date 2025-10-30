package com.real.interview.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.real.interview.entity.Job;
import com.real.interview.service.JobExecutionService;

@Component
public class KafkaMessageConsumer {

    private static final Logger logger = LoggerFactory.getLogger(KafkaMessageConsumer.class);

    private final ObjectMapper objectMapper;
    private final JobExecutionService jobExecutionService;

    public KafkaMessageConsumer(ObjectMapper objectMapper, JobExecutionService jobExecutionService) {
        this.objectMapper = objectMapper;
        this.jobExecutionService = jobExecutionService;
        logger.info("✅ KafkaMessageConsumer bean created");
    }

    // @KafkaListener(topics = "job-execution-topic-test", groupId =
    // "${spring.kafka.consumer.group-id}")
    @KafkaListener(topics = "job-execution", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeJobMessage(@Payload String jobJson, Acknowledgment acknowledgment) {
        logger.info("📨 Received job message from Kafka | Message length: {}", jobJson != null ? jobJson.length() : 0);

        try {
            Job job = objectMapper.readValue(jobJson, Job.class);
            logger.info("🔄 Processing job | Job ID: {} | API URL: {}", job.getId(), job.getApiUrl());

            jobExecutionService.executeJob(job);
            acknowledgment.acknowledge();

            logger.info("✅ Job {} processed successfully", job.getId());

        } catch (Exception e) {
            logger.error("❌ Error processing job message | Error: {}", e.getMessage(), e);
            // Always acknowledge to prevent infinite reprocessing
            // Messages are already being retried by the scheduler
            acknowledgment.acknowledge();
        }
    }

    @KafkaListener(topics = "merchant-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeMerchantMessage(@Payload String message, Acknowledgment acknowledgment) {
        logger.info("Processing merchant message: {}", message);
        // Process merchant-specific logic here
        acknowledgment.acknowledge();
    }

}
