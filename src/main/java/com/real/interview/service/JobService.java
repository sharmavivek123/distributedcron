package com.real.interview.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.real.interview.entity.Job;
import com.real.interview.entity.JobExecution;
import com.real.interview.repository.JobExecutionRepo;
import com.real.interview.repository.JobRepo;

@Service
public class JobService {

    @Autowired
    private JobRepo jobRepo;

    @Autowired
    private JobExecutionRepo jobExecutionRepo;

    public Job save(Job job) {
        return jobRepo.save(job);
    }

    public Job findByApiUrl(String apiUrl) {
        return jobRepo.findByApiUrl(apiUrl);
    }

    public Job findById(String jobId) {
        return jobRepo.findById(jobId).orElse(null);
    }

    public List<JobExecution> getLastTenExecutions(String jobId) {
        List<JobExecution> executions = jobExecutionRepo.findByJobId(jobId);
        return executions.stream().limit(10).toList();
    }
}
