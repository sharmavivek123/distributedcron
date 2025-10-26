-- Update cron_schedule table to use enum names instead of display names
USE realdb;

-- Update existing records to use enum codes
UPDATE cron_schedule 
SET type = 'JOB_SCHEDULER' 
WHERE type = 'Job Scheduler';

UPDATE cron_schedule 
SET type = 'CLEANUP_OLD_FAILED_RECORDS' 
WHERE type = 'Cleanup Old Failed Records';

UPDATE cron_schedule 
SET type = 'DISABLE_OLD_JOBS' 
WHERE type = 'Disable Old Jobs';

UPDATE cron_schedule 
SET type = 'RESET_FAILED_JOBS' 
WHERE type = 'Reset Failed Jobs';

-- Verify the changes
SELECT * FROM cron_schedule;

