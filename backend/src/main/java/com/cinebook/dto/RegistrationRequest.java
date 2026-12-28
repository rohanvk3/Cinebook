package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(name = "Registration")
public record RegistrationRequest(
    @NotBlank @Email @Size(max = 254) String email,
    @Size(min = 8, max = 72) String password,
    @NotBlank @Size(max = 60) String name,
    @NotBlank @Pattern(regexp = "[0-9]{6}") String code) {}
