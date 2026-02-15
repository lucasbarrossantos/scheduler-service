package com.globo.scheduler.controller;

import com.globo.scheduler.domain.Scheduler;
import com.globo.scheduler.dto.SchedulerRequest;
import com.globo.scheduler.exception.RouteAlreadyScheduledException;
import com.globo.scheduler.mapper.SchedulerMapper;
import com.globo.scheduler.service.SchedulerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SchedulerManualControllerTest {

    @Mock
    private SchedulerService schedulerService;

    @Mock
    private SchedulerMapper schedulerMapper;

    @InjectMocks
    private SchedulerManualController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void executeJobManually_success() {
        UUID id = UUID.randomUUID();
        Scheduler scheduler = mock(Scheduler.class);
        when(schedulerService.getSchedulerById(id)).thenReturn(scheduler);
        doNothing().when(schedulerService).executeJobAsync(scheduler);

        ResponseEntity<String> response = controller.executeJobManually(id);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Job execution started successfully.", response.getBody());
    }

    @Test
    void executeJobManually_failure() {
        UUID id = UUID.randomUUID();
        Scheduler scheduler = mock(Scheduler.class);
        when(schedulerService.getSchedulerById(id)).thenReturn(scheduler);
        doThrow(new RuntimeException("fail")).when(schedulerService).executeJobAsync(scheduler);

        ResponseEntity<String> response = controller.executeJobManually(id);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Job execution failed: fail"));
    }

    @Test
    void createScheduler_success() {
        SchedulerRequest request = mock(SchedulerRequest.class);
        Scheduler entity = mock(Scheduler.class);
        Scheduler saved = mock(Scheduler.class);
        when(schedulerMapper.toEntity(request)).thenReturn(entity);
        when(schedulerService.saveScheduler(entity)).thenReturn(saved);

        ResponseEntity<Scheduler> response = controller.createScheduler(request);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(saved, response.getBody());
    }

    @Test
    void createScheduler_routeAlreadyScheduled() {
        SchedulerRequest request = mock(SchedulerRequest.class);
        Scheduler entity = mock(Scheduler.class);
        when(schedulerMapper.toEntity(request)).thenReturn(entity);
        when(schedulerService.saveScheduler(entity)).thenThrow(new RouteAlreadyScheduledException("/rota"));

        assertThrows(RouteAlreadyScheduledException.class, () -> controller.createScheduler(request));
    }
}
