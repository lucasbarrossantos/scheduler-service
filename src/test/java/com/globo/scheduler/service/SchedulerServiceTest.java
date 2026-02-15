package com.globo.scheduler.service;

import com.globo.scheduler.domain.Scheduler;
import com.globo.scheduler.domain.enums.StatusExecution;
import com.globo.scheduler.exception.RouteAlreadyScheduledException;
import com.globo.scheduler.repository.SchedulerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.task.TaskExecutor;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SchedulerServiceTest {

    @Mock
    private SchedulerRepository schedulerRepository;
    @Mock
    private RestTemplate restTemplate;
    @Mock
    private TaskExecutor schedulerTaskExecutor;

    @InjectMocks
    private SchedulerService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void executeScheduledJobs_success() {
        Scheduler job = mock(Scheduler.class);
        when(schedulerRepository.findAllActiveJobs()).thenReturn(Arrays.asList(job));

        SchedulerService spyService = spy(service);

        doNothing().when(spyService).executeJobAsync(job);

        spyService.executeScheduledJobs();
        verify(spyService).executeJobAsync(job);
    }

    @Test
    void executeScheduledJobs_failure() {

        Scheduler job = mock(Scheduler.class);

        when(schedulerRepository.findAllActiveJobs()).thenReturn(Arrays.asList(job));
        SchedulerService spyService = spy(service);

        doNothing().when(spyService).executeJobAsync(job);
        doThrow(new RuntimeException()).when(spyService).executeJobAsync(job);

        spyService.executeScheduledJobs();

        verify(job).setStatus(StatusExecution.FAILED);
        verify(job).setLastExecutedAt(any(LocalDateTime.class));
        verify(schedulerRepository, atLeastOnce()).save(job);
    }

    @Test
    void executeJobAsync_success() {

        Scheduler job = mock(Scheduler.class);

        when(job.getName()).thenReturn("Job");
        when(job.getId()).thenReturn(UUID.randomUUID());
        when(job.getUrl()).thenReturn("http://localhost");
        when(schedulerRepository.save(job)).thenReturn(job);

        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(schedulerTaskExecutor).execute(any());

        when(restTemplate.postForEntity(anyString(), any(), eq(Void.class))).thenReturn(new org.springframework.http.ResponseEntity<>(org.springframework.http.HttpStatus.OK));

        service.executeJobAsync(job);

        verify(job).setStatus(StatusExecution.IN_PROGRESS);
        verify(job).setStatus(StatusExecution.SUCCESS);
        verify(schedulerRepository, atLeastOnce()).save(job);
    }

    @Test
    void executeJobAsync_failure() {

        Scheduler job = mock(Scheduler.class);

        when(job.getName()).thenReturn("Job");
        when(job.getId()).thenReturn(UUID.randomUUID());
        when(job.getUrl()).thenReturn("http://localhost");
        when(schedulerRepository.save(job)).thenReturn(job);

        doAnswer(invocation -> {
            Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        }).when(schedulerTaskExecutor).execute(any());

        when(restTemplate.postForEntity(anyString(), any(), eq(Void.class))).thenThrow(new RuntimeException());

        service.executeJobAsync(job);

        verify(job).setStatus(StatusExecution.IN_PROGRESS);
        verify(job).setStatus(StatusExecution.FAILED);
        verify(schedulerRepository, atLeastOnce()).save(job);
    }

    @Test
    void getSchedulerById_found() {
        UUID id = UUID.randomUUID();
        Scheduler job = mock(Scheduler.class);

        when(schedulerRepository.findById(id)).thenReturn(Optional.of(job));

        Scheduler result = service.getSchedulerById(id);
        assertEquals(job, result);
    }

    @Test
    void getSchedulerById_notFound() {
        UUID id = UUID.randomUUID();
        when(schedulerRepository.findById(id)).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.getSchedulerById(id));

        assertTrue(ex.getMessage().contains("Scheduler not found"));
    }

    @Test
    void saveScheduler_newScheduler() {
        Scheduler scheduler = mock(Scheduler.class);

        when(scheduler.getUrl()).thenReturn("/rota");
        when(schedulerRepository.findByUrl("/rota")).thenReturn(null);
        when(schedulerRepository.save(scheduler)).thenReturn(scheduler);

        Scheduler result = service.saveScheduler(scheduler);

        assertEquals(scheduler, result);
    }

    @Test
    void saveScheduler_duplicateRoute() {
        Scheduler scheduler = mock(Scheduler.class);
        Scheduler existing = mock(Scheduler.class);

        when(scheduler.getUrl()).thenReturn("/rota");
        when(scheduler.getId()).thenReturn(UUID.randomUUID());
        when(existing.getId()).thenReturn(UUID.randomUUID());
        when(schedulerRepository.findByUrl("/rota")).thenReturn(existing);

        Exception ex = assertThrows(RouteAlreadyScheduledException.class, () -> service.saveScheduler(scheduler));

        assertTrue(ex.getMessage().contains("rota"));
    }
}
