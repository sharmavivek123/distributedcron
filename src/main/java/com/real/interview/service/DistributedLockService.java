package com.real.interview.service;

import java.net.InetAddress;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.real.interview.entity.CronSchedule;
import com.real.interview.enums.CronJobType;
import com.real.interview.repository.CronScheduleRepo;

import jakarta.annotation.PostConstruct;

/**
 * Service to handle distributed locks for cron jobs
 * Ensures only one instance executes each cron job at a time
 */
@Service
public class DistributedLockService {

    private static final Logger logger = LoggerFactory.getLogger(DistributedLockService.class);
    private static final int WAIT_TIME = 100;

    @Autowired
    private CronScheduleRepo cronScheduleRepo;

    private final String instanceIp;

    public DistributedLockService() {
        this.instanceIp = getInstanceIp();
    }

    @PostConstruct
    public void init() {
        logger.info("📍 Distributed Lock Service initialized | Instance IP: {}", instanceIp);
    }

    /**
     * Try to acquire lock for cron job execution
     * Simple logic:
     * 1. If last execution < 5 sec ago AND same host: just update timestamps
     * 2. If last execution < 5 sec ago AND different host: ignore (return false)
     * 3. If last execution > 5 sec ago: take over (replace IP and update
     * timestamps)
     * 
     * @param cronType Cron job type
     * @return true if lock acquired (this instance should execute), false otherwise
     */
    public boolean tryAcquireLock(CronJobType cronType) {
        logger.info("🔒 Attempting to acquire lock for: {} | Instance: {}", cronType.getName(), instanceIp);

        try {
            LocalDateTime now = LocalDateTime.now();
            CronSchedule schedule = cronScheduleRepo.findByType(cronType.getCode());

            // If no record exists, create one
            if (schedule == null) {
                schedule = new CronSchedule();
                schedule.setType(cronType.getCode());
                schedule.setInstanceIp(instanceIp);
                schedule.setLastExecutionTime(now);
                schedule.setUpdatedAt(now);
                cronScheduleRepo.save(schedule);
                logger.info("✅ Lock acquired (new) | Cron: {} | Instance: {}", cronType.getName(), instanceIp);
                return true;
            }

            // Calculate time difference
            long secondsSinceLastExecution = java.time.Duration.between(schedule.getLastExecutionTime(), now)
                    .getSeconds();

            // Case 1: Last execution was < 5 seconds ago
            if (secondsSinceLastExecution < WAIT_TIME) {
                // Same host - just update timestamps
                if (instanceIp.equals(schedule.getInstanceIp())) {
                    schedule.setLastExecutionTime(now);
                    schedule.setUpdatedAt(now);
                    cronScheduleRepo.save(schedule);
                    logger.info("✅ Lock renewed | Cron: {} | Same instance", cronType.getName());
                    return true;
                } else {
                    // Different host - ignore
                    logger.info(
                            "❌ Lock not acquired | Cron: {} | Another instance ({}) is master (last execution {}s ago)",
                            cronType.getName(), schedule.getInstanceIp(), secondsSinceLastExecution);
                    return false;
                }
            }

            // Case 2: Last execution was > 5 seconds ago - take over
            String previousMaster = schedule.getInstanceIp();
            schedule.setInstanceIp(instanceIp);
            schedule.setLastExecutionTime(now);
            schedule.setUpdatedAt(now);
            cronScheduleRepo.save(schedule);
            logger.info("✅ Lock acquired (taken over) | Cron: {} | Previous master: {} | New master: {}",
                    cronType.getName(), previousMaster, instanceIp);
            return true;

        } catch (Exception e) {
            logger.error("❌ Error acquiring lock for: {}", cronType.getName(), e);
            return false;
        }
    }

    /**
     * Initialize cron schedule record if doesn't exist
     * Call this during application startup for each cron type
     */
    public void initializeCronSchedule(CronJobType cronType) {
        try {
            CronSchedule existing = cronScheduleRepo.findByType(cronType.getCode());
            if (existing == null) {
                CronSchedule schedule = new CronSchedule();
                schedule.setType(cronType.getCode());
                schedule.setInstanceIp(instanceIp);
                schedule.setLastExecutionTime(LocalDateTime.now());
                schedule.setUpdatedAt(LocalDateTime.now());

                cronScheduleRepo.save(schedule);
                logger.info("✨ Initialized cron schedule | Type: {} | Code: {} | Instance: {}",
                        cronType.getName(), cronType.getCode(), instanceIp);
            }
        } catch (Exception e) {
            logger.error("❌ Error initializing cron schedule for: {}", cronType.getName(), e);
        }
    }

    /**
     * Get current instance IP address
     */
    private String getInstanceIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "unknown-" + System.currentTimeMillis();
        }
    }

    /**
     * Get current instance IP
     */
    public String getCurrentInstanceIp() {
        return instanceIp;
    }
}
