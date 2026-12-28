package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;

@Schema(name = "Show")
public record ShowRequest(
    @Positive int movie,
    @Positive int theatre,
    @Min(1) @Max(50) int screen,
    @Future @NotNull Instant starts,
    @Min(1) @Max(10000) int price,
    @Size(max = 24) String format) {}
