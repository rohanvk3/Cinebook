package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "Profile")
public record ProfileUpdate(@NotBlank @Size(max = 60) String name) {}
