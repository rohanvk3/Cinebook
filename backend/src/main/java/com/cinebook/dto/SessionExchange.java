package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

@Schema(name = "Exchange")
public record SessionExchange(
    @NotBlank @Size(max = 12000) String assertion, @NotNull UUID session) {}
