package com.real.interview.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;
import java.util.TreeSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Simple CRON Expression Parser to calculate next execution time.
 * 
 * Supported formats:
 * - "
 */
// 10*****" → Every 10 seconds*-"0 */5 * * * *"→Every 5 minutes*-"0 0 */2 * *
// *"→Every 2 hours*-"0 0 12 * * *"→Daily at noon*-"0 0 9 * * MON-FRI"→Weekdays
// at 9 AM*-"0 30 14 * * *"→Daily at 2:30 PM*/

// /**
// * Simple CRON Expression Parser to calculate next execution time.
// *
// * Supported formats:
// * - "*/10 * * * * *" → Every 10 seconds
// * - "0 */5 * * * *" → Every 5 minutes
// * - "0 0 */2 * * *" → Every 2 hours
// * - "0 0 12 * * *" → Daily at noon
// * - "0 0 9 * * MON-FRI" → Weekdays at 9 AM
// * - "0 30 14 * * *" → Daily at 2:30 PM
// */

@Service
public class CronExpressionParser {

    private static final Logger logger = LoggerFactory.getLogger(CronExpressionParser.class);

    /**
     * Calculate next execution time from CRON expression.
     */
    public LocalDateTime calculateNextRunTime(String cronExpression) {
        LocalDateTime now = LocalDateTime.now();
        logger.debug("🕐 Calculating next run time | Cron: {} | Now: {}", cronExpression, now);

        try {
            String[] parts = cronExpression.trim().split("\\s+");
            if (parts.length < 6) {
                logger.warn("⚠️ Invalid cron expression (need 6 parts): {}", cronExpression);
                return now.plusMinutes(1);
            }

            String second = parts[0];
            String minute = parts[1];
            String hour = parts[2];
            String dayOfMonth = parts[3];
            String month = parts[4];
            String dayOfWeek = parts[5];

            long secondIncrement = parseIncrement(second);
            long minuteIncrement = parseIncrement(minute);
            long hourIncrement = parseIncrement(hour);

            LocalDateTime nextRun;

            if (secondIncrement > 0) {
                nextRun = now.plusSeconds(secondIncrement);
            } else if (minuteIncrement > 0) {
                nextRun = now.plusMinutes(minuteIncrement);
            } else if (hourIncrement > 0) {
                nextRun = now.plusHours(hourIncrement);
            } else if (isFixedTime(hour, minute, second)) {
                nextRun = calculateNextFixedTime(now, hour, minute, second);
            } else if (!dayOfWeek.equals("*")) {
                nextRun = calculateNextWeeklyTime(now, dayOfWeek, hour, minute, second);
            } else {
                nextRun = now.plusMinutes(1);
            }

            logger.debug("✅ Calculated next run time | Cron: {} | Next run: {}", cronExpression, nextRun);
            return nextRun;

        } catch (Exception e) {
            logger.error("❌ Error calculating next run time for cron: {}", cronExpression, e);
            return LocalDateTime.now().plusMinutes(1);
        }
    }

    private long parseIncrement(String field) {
        if (field.startsWith("*/")) {
            try {
                return Long.parseLong(field.substring(2));
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }

    private boolean isFixedTime(String hour, String minute, String second) {
        return !hour.contains("*") && !hour.contains("/") &&
                !minute.contains("*") && !minute.contains("/") &&
                !second.contains("*") && !second.contains("/");
    }

    private LocalDateTime calculateNextFixedTime(LocalDateTime now, String hour, String minute, String second) {
        try {
            int h = Integer.parseInt(hour);
            int m = Integer.parseInt(minute);
            int s = Integer.parseInt(second);

            LocalTime targetTime = LocalTime.of(h, m, s);
            LocalDateTime target = now.with(targetTime);

            if (target.isBefore(now) || target.equals(now)) {
                return target.plusDays(1);
            }

            return target;
        } catch (NumberFormatException e) {
            return now.plusMinutes(1);
        }
    }

    private LocalDateTime calculateNextWeeklyTime(LocalDateTime now, String dayOfWeekPattern,
            String hour, String minute, String second) {
        Set<Integer> targetDays = parseDayOfWeek(dayOfWeekPattern);

        int targetHour = 0;
        int targetMinute = 0;
        int targetSecond = 0;

        try {
            if (!hour.equals("*"))
                targetHour = Integer.parseInt(hour);
            if (!minute.equals("*"))
                targetMinute = Integer.parseInt(minute);
            if (!second.equals("*"))
                targetSecond = Integer.parseInt(second);
        } catch (NumberFormatException e) {
            // Use defaults
        }

        for (int dayOffset = 0; dayOffset <= 7; dayOffset++) {
            LocalDateTime candidate = now.plusDays(dayOffset)
                    .withHour(targetHour)
                    .withMinute(targetMinute)
                    .withSecond(targetSecond);
            int candidateDay = candidate.getDayOfWeek().getValue();
            if (targetDays.contains(candidateDay) && candidate.isAfter(now)) {
                return candidate;
            }
        }
        return now.plusDays(7);
    }

    private Set<Integer> parseDayOfWeek(String pattern) {
        Set<Integer> days = new TreeSet<>();

        if (pattern.equals("*")) {
            for (int i = 1; i <= 7; i++)
                days.add(i);
            return days;
        }

        if (pattern.contains("-")) {
            String[] range = pattern.split("-");
            int start = parseDayName(range[0]);
            int end = parseDayName(range[1]);
            for (int i = start; i <= end; i++)
                days.add(i);
        } else if (pattern.contains(",")) {
            for (String day : pattern.split(",")) {
                days.add(parseDayName(day.trim()));
            }
        } else {
            days.add(parseDayName(pattern));
        }

        return days;
    }

    private int parseDayName(String day) {
        switch (day.toUpperCase()) {
            case "SUN":
            case "0":
            case "7":
                return 7;
            case "MON":
            case "1":
                return 1;
            case "TUE":
            case "2":
                return 2;
            case "WED":
            case "3":
                return 3;
            case "THU":
            case "4":
                return 4;
            case "FRI":
            case "5":
                return 5;
            case "SAT":
            case "6":
                return 6;
            default:
                return Integer.parseInt(day);
        }
    }
}
