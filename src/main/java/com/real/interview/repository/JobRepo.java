package com.real.interview.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.real.interview.entity.Job;

@Repository
public interface JobRepo extends JpaRepository<Job, String> {

    @Query("SELECT j FROM Job j WHERE j.isEnabled = true AND j.nextRunTime <= :now")
    List<Job> findJobsReadyToExecute(@Param("now") LocalDateTime now);

    List<Job> findByIsEnabledTrue();

    @Modifying
    @Transactional
    @Query("UPDATE Job j SET j.isEnabled = false, j.updatedAt = :now WHERE j.createdAt < :cutoffDate AND j.isEnabled = true")
    int disableOldJobs(@Param("now") LocalDateTime now, @Param("cutoffDate") LocalDateTime cutoffDate);

    Job findByApiUrl(String apiUrl);
}
