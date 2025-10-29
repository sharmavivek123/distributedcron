package com.real.interview.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.real.interview.DTO.JobRequest;
import com.real.interview.entity.Job;
import com.real.interview.entity.JobExecution;
import com.real.interview.service.CronExpressionParser;
import com.real.interview.service.JobService;

@RestController
@RequestMapping("/fam")
public class JobController {

    private static final Logger logger = LoggerFactory.getLogger(JobController.class);

    @Autowired
    private JobService jobService;

    @Autowired
    private CronExpressionParser cronParser;

    @PostMapping("/api/jobs")
    public ResponseEntity<Job> createJob(@RequestBody JobRequest request) {
        logger.info("📝 Job creation request | Schedule: {} | API URL: {} | Type: {} | Method: {}",
                request.getSchedule(), request.getApi(), request.getType(), request.getHttpMethod());

        try {
            // Check if job with this API URL already exists
            Job existingJob = jobService.findByApiUrl(request.getApi());
            boolean isUpdate = existingJob != null;

            Job job;
            if (existingJob != null) {
                logger.info("🔄 Existing job found with API URL: {}, updating job details",
                        request.getApi());
                job = existingJob;
            } else {
                logger.info("✨ Creating new job with ID: {}", UUID.randomUUID().toString());
                job = new Job();
                job.setId(UUID.randomUUID().toString());
                job.setApiUrl(request.getApi());
                job.setCreatedAt(LocalDateTime.now());
            }

            // Update job details
            String httpMethod = request.getHttpMethod() != null ? request.getHttpMethod() : "POST";
            job.setHttpMethod(httpMethod);

            // Handle empty request body - set to null instead of empty string for JSON
            // column
            String requestBody = request.getRequestBody();
            job.setRequestBody(requestBody != null && !requestBody.trim().isEmpty() ? requestBody : null);

            job.setExecutionType(request.getType());
            job.setCronSchedule(request.getSchedule());
            job.setIsEnabled(true);
            job.setUpdatedAt(LocalDateTime.now());

            // Calculate next run time based on CRON schedule
            LocalDateTime nextRunTime = cronParser.calculateNextRunTime(request.getSchedule());
            job.setNextRunTime(nextRunTime);

            Job savedJob = jobService.save(job);

            HttpStatus status = isUpdate ? HttpStatus.OK : HttpStatus.CREATED;
            logger.info("✅ Job {} successfully | Job ID: {} | Next Run: {} | Status: {}",
                    isUpdate ? "updated" : "created", savedJob.getId(), savedJob.getNextRunTime(), status);

            return ResponseEntity.status(status).body(savedJob);

        } catch (Exception e) {
            logger.error("❌ Error creating/updating job | API URL: {} | Error: {}",
                    request.getApi(), e.getMessage(), e);
            throw new RuntimeException("Error creating job: " + e.getMessage());
        }
    }

    /**
     * Get last 10 executions for a given job id
     * Returns: timestamp, HTTP status, time taken, and other execution details
     */
    @GetMapping("/api/jobs/{jobId}/executions")
    public ResponseEntity<List<JobExecution>> getLast10Executions(@PathVariable String jobId) {
        logger.info("📋 Requesting last 10 executions for job: {}", jobId);

        try {
            // Verify job exists
            Job job = jobService.findById(jobId);
            if (job == null) {
                logger.warn("⚠️ Job not found: {}", jobId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            List<JobExecution> executions = jobService.getLastTenExecutions(jobId);
            logger.info("✅ Found {} executions for job: {}", executions.size(), jobId);

            return ResponseEntity.ok(executions);

        } catch (Exception e) {
            logger.error("❌ Error fetching executions for job: {} | Error: {}", jobId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
