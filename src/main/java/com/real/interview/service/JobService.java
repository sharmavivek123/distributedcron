package com.real.interview.service;

import org.springframework.stereotype.Service;

import com.real.interview.entity.Job;
import com.real.interview.repository.JobRepo;

@Service
public class JobService {

    private final JobRepo jobRepo;

    public JobService(JobRepo jobRepo) {
        this.jobRepo = jobRepo;
    }

    public Job save(Job job) {
        return jobRepo.save(job);
    }

    public Job findByApiUrl(String apiUrl) {
        return jobRepo.findByApiUrl(apiUrl);
    }
}
