package com.real.interview.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "api_url", length = 2048, nullable = false, unique = true)
    private String apiUrl;

    @Column(name = "http_method", length = 10, nullable = false)
    private String httpMethod;

    @Column(name = "request_body", columnDefinition = "json")
    private String requestBody;

    @Column(name = "execution_type", length = 20, nullable = false)
    private String executionType;

    @Column(name = "cron_schedule", length = 100, nullable = false)
    private String cronSchedule;

    @Column(name = "next_run_time", nullable = false)
    private LocalDateTime nextRunTime;

    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}
