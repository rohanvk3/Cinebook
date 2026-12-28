package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "Theatre")
public record TheatreRequest(
    @NotBlank @Size(max = 80) String name,
    @NotBlank @Size(max = 50) String city,
    @Size(max = 180) String address) {}
