package com.real.interview.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.real.interview.entity.CronSchedule;

@Repository
public interface CronScheduleRepo extends JpaRepository<CronSchedule, String> {

    CronSchedule findByType(String type);
}
