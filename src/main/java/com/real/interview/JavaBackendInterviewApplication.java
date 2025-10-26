package com.real.interview;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.real.interview.enums.CronJobType;
import com.real.interview.service.DistributedLockService;

@SpringBootApplication
@EnableScheduling
@EnableAsync
public class JavaBackendInterviewApplication {

	private static final Logger logger = LoggerFactory.getLogger(JavaBackendInterviewApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(JavaBackendInterviewApplication.class, args);
	}

	@Bean
	public CommandLineRunner initializeCronSchedules(DistributedLockService distributedLockService) {
		return args -> {
			logger.info("═══════════════════════════════════════════════════");
			logger.info("🚀 Initializing cron schedules...");

			// Initialize all cron job schedules
			distributedLockService.initializeCronSchedule(CronJobType.JOB_SCHEDULER);
			distributedLockService.initializeCronSchedule(CronJobType.CLEANUP_OLD_FAILED_RECORDS);
			distributedLockService.initializeCronSchedule(CronJobType.DISABLE_OLD_JOBS);
			distributedLockService.initializeCronSchedule(CronJobType.RESET_FAILED_JOBS);

			logger.info("✅ All cron schedules initialized successfully");
			logger.info("═══════════════════════════════════════════════════");
		};
	}
}
