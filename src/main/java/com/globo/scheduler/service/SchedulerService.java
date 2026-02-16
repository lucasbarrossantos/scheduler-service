package com.globo.scheduler.service;

import com.globo.scheduler.domain.Scheduler;
import com.globo.scheduler.domain.enums.StatusExecution;
import com.globo.scheduler.exception.RouteAlreadyScheduledException;
import com.globo.scheduler.repository.SchedulerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerService {

    private final SchedulerRepository schedulerRepository;
    private final RestTemplate restTemplate;
    private final TaskExecutor schedulerTaskExecutor;

    /**
     * Scheduled task that runs every day at 08:00 AM
     */
    //@Scheduled(cron = "0 0 8 * * ?") // every day at 08:00 AM
    @Scheduled(cron = "*/10 * * * * *") // a cada 10 segundos
    @Transactional
    public void executeScheduledJobs() {
        log.info("Checking for jobs ready to execute at 08:00...");
        List<Scheduler> jobsToExecute = schedulerRepository.findAllActiveJobs();
        log.info("Found {} job(s) ready to execute", jobsToExecute.size());
        for (Scheduler job : jobsToExecute) {
            try {
                executeJobAsync(job);
            } catch (Exception e) {
                log.error("Error executing job: {} - {}", job.getName(), e.getMessage(), e);
                handleJobFailure(job);
            }
        }
    }

    public void executeJobAsync(Scheduler job) {
        log.info("Executing job asynchronously: {} [{}]", job.getName(), job.getId());
        job.setStatus(StatusExecution.IN_PROGRESS);
        schedulerRepository.save(job);
        schedulerTaskExecutor.execute(() -> {
            try {
                restTemplate.postForEntity(job.getUrl(), null, Void.class);
                log.info("Job executed successfully: {} [{}]", job.getName(), job.getId());
                job.setStatus(StatusExecution.SUCCESS);
            } catch (Exception e) {
                log.error("Error in async job execution: {} [{}] - {}", job.getName(), job.getId(), e.getMessage(), e);
                job.setStatus(StatusExecution.FAILED);
            } finally {
                job.setLastExecutedAt(LocalDateTime.now());
                schedulerRepository.save(job);
            }
        });
    }

    private void handleJobFailure(Scheduler job) {
        job.setStatus(StatusExecution.FAILED);
        job.setLastExecutedAt(LocalDateTime.now());
        schedulerRepository.save(job);
    }

    public Scheduler getSchedulerById(UUID id) {
        return schedulerRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Scheduler not found: " + id));
    }

    @Transactional
    public Scheduler saveScheduler(Scheduler scheduler) {
        Scheduler existing = schedulerRepository.findByUrl(scheduler.getUrl());
        if (existing != null && !existing.getId().equals(scheduler.getId())) {
            throw new RouteAlreadyScheduledException(scheduler.getUrl());
        }
        return schedulerRepository.save(scheduler);
    }
}
