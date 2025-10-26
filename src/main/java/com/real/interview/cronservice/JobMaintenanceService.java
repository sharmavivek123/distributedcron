package com.real.interview.cronservice;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.real.interview.entity.Job;
import com.real.interview.entity.JobExecution;
import com.real.interview.enums.CronJobType;
import com.real.interview.repository.JobExecutionRepo;
import com.real.interview.repository.JobRepo;
import com.real.interview.service.DistributedLockService;

/**
 * Job Maintenance Service
 * Runs cleanup tasks for jobs and job_executions tables
 */
@Component
public class JobMaintenanceService {

    private static final Logger logger = LoggerFactory.getLogger(JobMaintenanceService.class);

    @Autowired
    private JobExecutionRepo jobExecutionRepo;

    @Autowired
    private JobRepo jobRepo;

    @Autowired
    private DistributedLockService distributedLockService;

    /**
     * Runs daily at 2 AM to delete permanently failed execution records older than
     * 90 days
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Async
    public void deleteOldFailedRecords() {
        logger.info("🔄 {} | Starting cleanup of old failed execution records...",
                CronJobType.CLEANUP_OLD_FAILED_RECORDS.getName());

        // Check distributed lock
        if (!distributedLockService.tryAcquireLock(CronJobType.CLEANUP_OLD_FAILED_RECORDS)) {
            return;
        }

        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(90);
            String status = "FAILED_PERMANENT";

            // Delete records with status 'FAILED_PERMANENT' older than 90 days
            int deletedCount = jobExecutionRepo.deleteByStatusAndCreatedAtBefore(status, cutoffDate);

            logger.info("Deleted {} old failed execution records", deletedCount);

        } catch (Exception e) {
            logger.error("Error deleting old failed records", e);
        }
    }

    /**
     * Runs daily at 3 AM to disable jobs created more than 1 year ago
     */
    @Scheduled(cron = "0 0 3 * * *")
    @Async
    public void disableOldJobs() {
        logger.info("🔄 {} | Starting cleanup of old jobs...",
                CronJobType.DISABLE_OLD_JOBS.getName());

        // Check distributed lock
        if (!distributedLockService.tryAcquireLock(CronJobType.DISABLE_OLD_JOBS)) {
            return;
        }

        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime cutoffDate = now.minusYears(1);

            // Disable jobs created more than 1 year ago
            int disabledCount = jobRepo.disableOldJobs(now, cutoffDate);

            logger.info("Disabled {} old jobs", disabledCount);

        } catch (Exception e) {
            logger.error("Error disabling old jobs", e);
        }
    }

    /**
     * Runs every 6 hours to reset jobs that failed 3 times
     */
    @Scheduled(fixedRate = 21600000) // 6 hours in milliseconds
    @Async
    public void resetFailedJobs() {
        logger.info("🔄 {} | Starting reset of failed jobs (retry_count >= 3)...",
                CronJobType.RESET_FAILED_JOBS.getName());

        // Check distributed lock
        if (!distributedLockService.tryAcquireLock(CronJobType.RESET_FAILED_JOBS)) {
            return;
        }

        try {
            // Find all permanently failed executions
            List<JobExecution> failedPermanent = jobExecutionRepo.findPermanentlyFailedExecutions();

            for (JobExecution execution : failedPermanent) {
                // Get the job
                Job job = jobRepo.findById(execution.getJobId()).orElse(null);
                if (job != null && Boolean.TRUE.equals(job.getIsEnabled())) {
                    // Calculate next run time: execution.nextRetryTime + 6 hours (or now + 6h if
                    // null)
                    LocalDateTime baseTime = execution.getNextRetryTime() != null
                            ? execution.getNextRetryTime()
                            : LocalDateTime.now();
                    LocalDateTime nextRun = baseTime.plusHours(6);

                    // Update job's next_run_time
                    job.setNextRunTime(nextRun);
                    job.setUpdatedAt(LocalDateTime.now());
                    jobRepo.save(job);

                    // Reset execution record
                    execution.setRetryCount(0);
                    execution.setStatus("RESET");
                    execution.setNextRetryTime(nextRun);
                    jobExecutionRepo.save(execution);

                    logger.info("Reset job {} - next_run_time: {}", job.getId(), nextRun);
                }
            }

            logger.info("Processed {} permanently failed executions", failedPermanent.size());

        } catch (Exception e) {
            logger.error("Error resetting failed jobs", e);
        }
    }
}
