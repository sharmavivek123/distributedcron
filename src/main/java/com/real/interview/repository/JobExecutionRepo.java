package com.real.interview.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.real.interview.entity.JobExecution;

@Repository
public interface JobExecutionRepo extends JpaRepository<JobExecution, Long> {

    @Modifying
    @Transactional
    @Query("DELETE FROM JobExecution j WHERE j.status = :status AND j.createdAt < :cutoffDate")
    int deleteByStatusAndCreatedAtBefore(@Param("status") String status, @Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("SELECT j FROM JobExecution j WHERE j.status = :status AND j.createdAt < :cutoffDate")
    List<JobExecution> findOldFailedRecords(@Param("status") String status,
            @Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("SELECT j FROM JobExecution j WHERE j.status = 'FAILED' AND j.retryCount < 3 AND (j.nextRetryTime IS NULL OR j.nextRetryTime <= :now)")
    List<JobExecution> findFailedExecutionsReadyToRetry(@Param("now") LocalDateTime now);

    @Query("SELECT j FROM JobExecution j WHERE j.jobId = :jobId ORDER BY j.createdAt DESC")
    List<JobExecution> findByJobId(@Param("jobId") String jobId);

    @Query("SELECT j FROM JobExecution j WHERE j.jobId = :jobId ORDER BY j.createdAt DESC")
    List<JobExecution> findTop10ByJobIdOrderByCreatedAtDesc(@Param("jobId") String jobId, Pageable pageable);

    @Query("SELECT j FROM JobExecution j WHERE j.status = 'FAILED_PERMANENT' OR (j.retryCount >= 3 AND j.status = 'FAILED')")
    List<JobExecution> findPermanentlyFailedExecutions();
}
