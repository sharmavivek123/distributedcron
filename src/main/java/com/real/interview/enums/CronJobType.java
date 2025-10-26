package com.real.interview.enums;

/**
 * Enum for defining different types of cron jobs in the system
 */
public enum CronJobType {

    /**
     * Job Scheduler
     * Runs every 1 second
     * Purpose: Fetches eligible jobs and pushes them to Kafka for execution
     * Service: CronJobService.runEverySecond()
     */
    JOB_SCHEDULER("Job Scheduler", "Every 1 second",
            "Fetches eligible jobs and failed executions, pushes to Kafka"),

    /**
     * Cleanup Old Failed Records
     * Runs daily at 2:00 AM
     * Purpose: Deletes permanently failed execution records older than 90 days
     * Service: JobMaintenanceService.deleteOldFailedRecords()
     */
    CLEANUP_OLD_FAILED_RECORDS("Cleanup Old Failed Records", "Daily at 2:00 AM",
            "Deletes FAILED_PERMANENT execution records older than 90 days"),

    /**
     * Disable Old Jobs
     * Runs daily at 3:00 AM
     * Purpose: Disables jobs that were created more than 1 year ago
     * Service: JobMaintenanceService.disableOldJobs()
     */
    DISABLE_OLD_JOBS("Disable Old Jobs", "Daily at 3:00 AM",
            "Disables jobs created more than 1 year ago"),

    /**
     * Reset Failed Jobs
     * Runs every 6 hours
     * Purpose: Resets jobs that failed 3 times and reschedules them after 6 hours
     * Service: JobMaintenanceService.resetFailedJobs()
     */
    RESET_FAILED_JOBS("Reset Failed Jobs", "Every 6 hours",
            "Resets permanently failed jobs and reschedules them after 6 hours delay");

    private final String name;
    private final String schedule;
    private final String description;

    CronJobType(String name, String schedule, String description) {
        this.name = name;
        this.schedule = schedule;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getSchedule() {
        return schedule;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Get database code for storage in cron_schedule table
     * Returns the enum constant name (e.g., "JOB_SCHEDULER")
     */
    public String getCode() {
        return this.name();
    }

    @Override
    public String toString() {
        return String.format("%s | Schedule: %s | %s", name, schedule, description);
    }
}
