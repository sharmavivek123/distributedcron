package com.real.interview.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Entity to track cron job execution across distributed instances
 * Implements distributed lock pattern using database
 */
@Data
@Entity
@Table(name = "cron_schedule")
public class CronSchedule {

    @Id
    @Column(name = "type", length = 50)
    private String type;

    @Column(name = "instance_ip", length = 50, nullable = false)
    private String instanceIp;

    @Column(name = "last_execution_time", nullable = false)
    private LocalDateTime lastExecutionTime;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
