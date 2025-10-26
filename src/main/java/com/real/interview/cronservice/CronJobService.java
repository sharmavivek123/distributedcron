package com.real.interview.cronservice;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.real.interview.entity.Job;
import com.real.interview.entity.JobExecution;
import com.real.interview.enums.CronJobType;
import com.real.interview.producer.KafkaMessageProducer;
import com.real.interview.repository.JobExecutionRepo;
import com.real.interview.repository.JobRepo;
import com.real.interview.service.DistributedLockService;

@Component
public class CronJobService {

    private static final Logger logger = LoggerFactory.getLogger(CronJobService.class);

    @Autowired
    private JobRepo jobRepo;

    @Autowired
    private JobExecutionRepo jobExecutionRepo;

    @Autowired
    private KafkaMessageProducer kafkaProducer;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DistributedLockService distributedLockService;

    // Runs every second to fetch jobs and push to Kafka
    @Scheduled(fixedRate = 1000)
    @Async
    public void runEverySecond() {
        LocalDateTime now = LocalDateTime.now();
        logger.debug("🕐 {} triggered at: {}", CronJobType.JOB_SCHEDULER, now);

        // Check distributed lock - only execute if this instance acquires the lock
        if (!distributedLockService.tryAcquireLock(CronJobType.JOB_SCHEDULER)) {
            return; // Another instance is handling this
        }

        try {
            // 1. Fetch eligible jobs (enabled and next_run_time <= now)
            List<Job> readyJobs = jobRepo.findJobsReadyToExecute(now);
            logger.info("📋 Found {} eligible jobs ready to execute", readyJobs.size());

            // 2. Fetch failed job executions (status=FAILED, retry_count < 3,
            // next_retry_time <= now)
            List<JobExecution> failedExecutions = jobExecutionRepo.findFailedExecutionsReadyToRetry(now);
            logger.info("🔄 Found {} failed executions ready to retry", failedExecutions.size());

            // Push jobs to Kafka
            if (!readyJobs.isEmpty()) {
                logger.info("📤 Pushing {} jobs to Kafka", readyJobs.size());
                for (Job job : readyJobs) {
                    pushJobToKafka(job, false);
                }
            } else {
                logger.debug("✨ No jobs to push at this time");
            }

            // Push failed executions to Kafka for retry
            if (!failedExecutions.isEmpty()) {
                logger.info("🔄 Retrying {} failed executions", failedExecutions.size());
                for (JobExecution execution : failedExecutions) {
                    Job job = jobRepo.findById(execution.getJobId()).orElse(null);
                    if (job != null && Boolean.TRUE.equals(job.getIsEnabled())) {
                        pushJobToKafka(job, true);
                    } else {
                        logger.warn("⚠️ Cannot retry job {} - job not found or disabled", execution.getJobId());
                    }
                }
            }

        } catch (Exception e) {
            logger.error("❌ Error in cron job service", e);
        }
    }

    private void pushJobToKafka(Job job, boolean isRetry) {
        try {
            String jobJson = objectMapper.writeValueAsString(job);
            String action = isRetry ? "retrying" : "pushing";

            logger.info("📤 {} job {} to Kafka topic: job-execution-topic",
                    action.substring(0, 1).toUpperCase() + action.substring(1),
                    job.getId());

            kafkaProducer.sendMessage("job-execution-topic", job.getId(), jobJson)
                    .thenAccept(result -> {
                        logger.info("✅ Job {} sent to Kafka | Topic: {} | Partition: {} | Offset: {}",
                                job.getId(),
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    })
                    .exceptionally(ex -> {
                        logger.error("❌ Failed to send job {} to Kafka: {}",
                                job.getId(), ex.getMessage(), ex);
                        return null;
                    });
        } catch (Exception e) {
            logger.error("❌ Error pushing job {} to Kafka", job.getId(), e);
        }
    }
}
