package com.globo.scheduler.mapper;

import com.globo.scheduler.domain.Scheduler;
import com.globo.scheduler.dto.SchedulerRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SchedulerMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "PENDING")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "executed", constant = "false")
    @Mapping(target = "lastExecutedAt", ignore = true)
    Scheduler toEntity(SchedulerRequest request);
}
