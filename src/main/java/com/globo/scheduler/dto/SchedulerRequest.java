package com.globo.scheduler.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SchedulerRequest(
    @NotBlank String name,
    @NotBlank String url,
    @NotNull Boolean active
) {}
