package com.real.interview.service;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.real.interview.entity.Job;
import com.real.interview.entity.JobExecution;
import com.real.interview.repository.JobExecutionRepo;
import com.real.interview.repository.JobRepo;

@Service
public class JobExecutionService {

    private static final Logger logger = LoggerFactory.getLogger(JobExecutionService.class);

    private final JobExecutionRepo jobExecutionRepo;
    private final JobRepo jobRepo;
    private final CronExpressionParser cronParser;
    private final RestTemplate restTemplate = new RestTemplate();

    public JobExecutionService(JobExecutionRepo jobExecutionRepo, JobRepo jobRepo,
            CronExpressionParser cronParser) {
        this.jobExecutionRepo = jobExecutionRepo;
        this.jobRepo = jobRepo;
        this.cronParser = cronParser;
    }

    public void executeJob(Job job) {
        logger.info("🚀 Executing job: {} | Target API: {} | HTTP Method: {} | Request Body: {}",
                job.getId(), job.getApiUrl(), job.getHttpMethod(), job.getRequestBody());

        LocalDateTime scheduledAt = LocalDateTime.now();
        long startMillis = System.currentTimeMillis();

        JobExecution execution = createExecutionRecord(job, scheduledAt);

        try {
            // Prepare HTTP request
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(job.getRequestBody(), headers);

            logger.info("📤 Sending HTTP {} request to: {}", job.getHttpMethod(), job.getApiUrl());
            ResponseEntity<String> response = restTemplate.exchange(
                    job.getApiUrl(),
                    HttpMethod.valueOf(job.getHttpMethod()),
                    entity,
                    String.class);
            long durationMs = System.currentTimeMillis() - startMillis;

            LocalDateTime executedAt = LocalDateTime.now();

            logger.info("📥 Response received | Status Code: {} | Response Body: {} | Duration: {}ms",
                    response.getStatusCode(), response.getBody(), durationMs);

            // Save successful execution record
            execution.setStatus("SUCCESS");
            execution.setHttpStatus(response.getStatusCode().value());
            execution.setResponseBody(response.getBody());
            execution.setDurationMs(durationMs);
            execution.setExecutedAt(executedAt);
            execution.setCreatedAt(executedAt);
            jobExecutionRepo.save(execution);

            // Job SUCCESS - update job table's next_run_time
            updateJobNextRunTime(job);
            logger.info("✅ Job {} executed successfully | Next run time: {} | Duration: {}ms",
                    job.getId(), job.getNextRunTime(), durationMs);

        } catch (Exception e) {
            logger.error("❌ Job execution failed for job: {}", job.getId());
            long durationMs = System.currentTimeMillis() - startMillis;

            if (!job.getExecutionType().equalsIgnoreCase("EXACTLY_ONCE")) {
                handleJobFailure(job, execution, e, durationMs);
            } else {
                // For EXACTLY_ONCE, just save the failure but don't retry
                execution.setStatus("FAILED");
                execution.setResponseBody(e.getMessage());
                execution.setDurationMs(durationMs);
                execution.setExecutedAt(LocalDateTime.now());
                execution.setCreatedAt(LocalDateTime.now());
                jobExecutionRepo.save(execution);
            }
        }
    }

    private JobExecution createExecutionRecord(Job job, LocalDateTime scheduledAt) {
        JobExecution execution = new JobExecution();
        execution.setJobId(job.getId());
        execution.setStatus("RUNNING");
        execution.setScheduledAt(scheduledAt);
        execution.setRetryCount(0);
        execution.setCreatedAt(LocalDateTime.now());
        return jobExecutionRepo.save(execution);
    }

    private void handleJobFailure(Job job, JobExecution execution, Exception e, long durationMs) {
        logger.error("Job {} FAILED: {}", job.getId(), e.getMessage());

        LocalDateTime executedAt = LocalDateTime.now();
        execution.setRetryCount(execution.getRetryCount() + 1);
        execution.setStatus("FAILED");
        execution.setResponseBody(e.getMessage());
        execution.setDurationMs(durationMs);
        execution.setExecutedAt(executedAt);
        execution.setCreatedAt(executedAt);

        // Compute next_retry_time
        LocalDateTime nextRetryTime = cronParser.calculateNextRunTime(job.getCronSchedule());
        execution.setNextRetryTime(nextRetryTime);

        // If retry_count >= 3, mark as permanent failure
        if (execution.getRetryCount() >= 3) {
            handlePermanentFailure(job, execution);
        } else {
            saveFailedExecution(job, execution, nextRetryTime);
        }
    }

    private void handlePermanentFailure(Job job, JobExecution execution) {
        logger.warn("Job {} PERMANENTLY_FAILED after 3 retries", job.getId());
        execution.setStatus("FAILED_PERMANENT");

        // Save the execution (don't delete - let scheduler reset it)
        jobExecutionRepo.save(execution);

        // Don't update job table here - let the 6-hour scheduler reset it
    }

    private void saveFailedExecution(Job job, JobExecution execution, LocalDateTime nextRetryTime) {
        jobExecutionRepo.save(execution);
        logger.info("Job {} failed - retry_count: {}, next_retry_time: {}",
                job.getId(), execution.getRetryCount(), nextRetryTime);
    }

    private JobExecution getOrCreateExecution(String jobId) {
        // Find latest execution for this job (fetch by jobId from DB)
        java.util.List<JobExecution> executions = jobExecutionRepo.findByJobId(jobId);

        if (!executions.isEmpty()) {
            // Return the most recent execution
            return executions.get(0);
        }

        // Create new execution if none exists
        JobExecution execution = new JobExecution();
        execution.setJobId(jobId);
        execution.setRetryCount(0);
        execution.setScheduledAt(LocalDateTime.now());
        return execution;
    }

    private void updateJobNextRunTime(Job job) {
        // Calculate next run time based on CRON schedule
        LocalDateTime nextRun = cronParser.calculateNextRunTime(job.getCronSchedule());
        job.setNextRunTime(nextRun);
        job.setUpdatedAt(LocalDateTime.now());
        jobRepo.save(job);
        logger.info("Updated next run time for job {}: {}", job.getId(), nextRun);
    }
}
