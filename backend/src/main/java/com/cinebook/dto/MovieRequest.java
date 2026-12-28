package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(name = "Movie")
public record MovieRequest(
    @NotBlank @Size(max = 80) String title,
    @NotBlank @Size(max = 50) String genre,
    @NotBlank @Size(max = 40) String language,
    @Min(1) @Max(240) int minutes,
    @NotBlank @Size(max = 1000) String story,
    @Min(1) @Max(12) int art,
    @NotBlank @Size(max = 10) String certificate,
    @Size(max = 100) String director,
    @Size(max = 250) String actors,
    @Size(max = 500000) String poster,
    @Pattern(regexp = "([A-Za-z0-9_-]{11})?") String trailer) {}
