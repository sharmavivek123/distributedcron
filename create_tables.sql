-- ============================================================
-- Database Schema for Java Backend Interview Project
-- Database: realdb
-- ============================================================

USE realdb;

-- ============================================================
-- Table: jobs
-- Description: Stores scheduled job configurations
-- ============================================================
CREATE TABLE IF NOT EXISTS jobs (
    id VARCHAR(36) PRIMARY KEY,
    api_url VARCHAR(2048) NOT NULL UNIQUE,
    http_method VARCHAR(10) NOT NULL,
    request_body JSON,
    execution_type VARCHAR(20) NOT NULL,
    cron_schedule VARCHAR(100) NOT NULL,
    next_run_time DATETIME NOT NULL,
    is_enabled BOOLEAN NOT NULL DEFAULT true,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    
    INDEX idx_is_enabled_next_run_time (is_enabled, next_run_time),
    INDEX idx_created_at (created_at),
    INDEX idx_api_url (api_url(255))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- Table: job_executions
-- Description: Stores job execution history and retry information
-- ============================================================
CREATE TABLE IF NOT EXISTS job_executions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL,
    http_status INT,
    response_body TEXT,
    duration_ms BIGINT,
    scheduled_at DATETIME NOT NULL,
    executed_at DATETIME,
    retry_count INT NOT NULL DEFAULT 0,
    next_retry_time DATETIME,
    created_at DATETIME NOT NULL,
    
    INDEX idx_job_id (job_id),
    INDEX idx_status_retry_count_next_retry (status, retry_count, next_retry_time),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- Table: cron_schedule
-- Description: Distributed lock for cron jobs across instances
-- Fields: type (cron job type), instance_ip (master instance), last_execution_time
-- ============================================================
CREATE TABLE IF NOT EXISTS cron_schedule (
    type VARCHAR(50) PRIMARY KEY,
    instance_ip VARCHAR(50) NOT NULL,
    last_execution_time DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- Useful Queries Index
-- ============================================================
-- 
-- 1. Find jobs ready to execute (Uses composite index):
--    SELECT * FROM jobs WHERE is_enabled = true AND next_run_time <= NOW();
--
-- 2. Find failed executions ready to retry (Uses composite index):
--    SELECT * FROM job_executions 
--    WHERE status = 'FAILED' AND retry_count < 3 
--    AND (next_retry_time IS NULL OR next_retry_time <= NOW());
--
-- 3. Find jobs by API URL:
--    SELECT * FROM jobs WHERE api_url = 'http://example.com/api';
--
-- 4. Find execution history for a job:
--    SELECT * FROM job_executions WHERE job_id = 'xxx' ORDER BY created_at DESC;
--
-- 5. Find permanently failed executions:
--    SELECT * FROM job_executions 
--    WHERE status = 'FAILED_PERMANENT' OR (retry_count >= 3 AND status = 'FAILED');
--
-- 6. Update job's next run time:
--    UPDATE jobs SET next_run_time = '2025-01-01 12:00:00', updated_at = NOW() WHERE id = 'xxx';
--
-- 7. Disable old jobs:
--    UPDATE jobs SET is_enabled = false, updated_at = NOW() 
--    WHERE created_at < '2024-01-01' AND is_enabled = true;
--
-- 8. Delete old failed records:
--    DELETE FROM job_executions WHERE status = 'FAILED' AND created_at < '2024-01-01';
--
-- 9. Check current master for a cron job:
--    SELECT * FROM cron_schedule WHERE type = 'Job Scheduler';
--
-- 10. List all cron masters:
--     SELECT * FROM cron_schedule;

-- ============================================================
-- Database Schema Complete
-- ============================================================
