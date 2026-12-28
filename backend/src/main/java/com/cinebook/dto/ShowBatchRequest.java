package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

@Schema(name = "Batch")
public record ShowBatchRequest(
    @Positive int movie,
    @Positive int theatre,
    @Min(1) @Max(50) int screen,
    @NotEmpty @Size(max = 56) List<@NotNull @Future Instant> starts,
    @Min(1) @Max(10000) int price,
    @Size(max = 24) String format,
    @Min(0) @Max(100) int weekend,
    @Min(0) @Max(100) int evening) {}
