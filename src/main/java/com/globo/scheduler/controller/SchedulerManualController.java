package com.globo.scheduler.controller;

import com.globo.scheduler.domain.Scheduler;
import com.globo.scheduler.dto.SchedulerRequest;
import com.globo.scheduler.mapper.SchedulerMapper;
import com.globo.scheduler.service.SchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/schedulers")
@RequiredArgsConstructor
public class SchedulerManualController {

    private final SchedulerService schedulerService;
    private final SchedulerMapper schedulerMapper;

    /**
     * Executa manualmente um job pelo ID
     */
    @PostMapping("/{id}/execute")
    public ResponseEntity<String> executeJobManually(@PathVariable UUID id) {
        log.info("Manual execution requested for job: {}", id);
        Scheduler scheduler = schedulerService.getSchedulerById(id);
        try {
            schedulerService.executeJobAsync(scheduler);
            return ResponseEntity.ok("Job execution started successfully.");
        } catch (Exception e) {
            log.error("Manual execution failed for job {}: {}", id, e.getMessage());
            return ResponseEntity.status(500).body("Job execution failed: " + e.getMessage());
        }
    }

    /**
     * Cria um novo agendamento
     */
    @PostMapping
    public ResponseEntity<Scheduler> createScheduler(@RequestBody SchedulerRequest request) {
        log.info("Creating new scheduler: {}", request.name());
        Scheduler entity = schedulerMapper.toEntity(request);
        Scheduler saved = schedulerService.saveScheduler(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}