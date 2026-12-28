package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(name = "Attempt")
public record EmailCodeAttempt(
    @Email @NotBlank @Size(max = 254) String email,
    @NotNull CodePurpose purpose,
    @NotBlank @Pattern(regexp = "[0-9]{6}") String code,
    @Size(max = 72) String password) {}
