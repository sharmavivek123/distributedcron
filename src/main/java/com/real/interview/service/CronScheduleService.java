package com.real.interview.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service to compute next execution time from CRON schedule
 */
@Service
public class CronScheduleService {

    /**
     * Calculate next execution time based on CRON schedule
     * Format: second minute hour day month dayOfWeek
     * Example: "31 10-15 1 * * MON-FRI" means: second 31, minutes 10-15, hour 1, every day, every month, Mon-Fri
     */
    public LocalDateTime calculateNextRunTime(String cronSchedule) {
        LocalDateTime now = LocalDateTime.now();
        
        // Parse CRON schedule (simplified version)
        // For production, use a proper CRON parser library like cron-utils
        String[] parts = cronSchedule.trim().split("\\s+");
        
        if (parts.length < 6) {
            // Invalid CRON format, return next minute
            return now.plusMinutes(1);
        }
        
        String second = parts[0];
        String minute = parts[1];
        String hour = parts[2];
        String day = parts[3];
        String month = parts[4];
        String dayOfWeek = parts[5];
        
        // For simplicity, calculate next minute
        // In production, use proper CRON parsing
        LocalDateTime nextRun = now.plusSeconds(10); // Simple: next 10 seconds
        
        return nextRun;
    }

    /**
     * Calculate next retry time (exponential backoff)
     */
    public LocalDateTime calculateNextRetryTime(int retryCount) {
        LocalDateTime now = LocalDateTime.now();
        
        // Exponential backoff: 2^retryCount seconds
        long delaySeconds = (long) Math.pow(2, retryCount);
        
        return now.plusSeconds(delaySeconds);
    }
}

