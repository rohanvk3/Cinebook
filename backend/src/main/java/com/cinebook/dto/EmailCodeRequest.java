package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(name = "Request")
public record EmailCodeRequest(
    @Email @NotBlank @Size(max = 254) String email, @NotNull CodePurpose purpose) {}
