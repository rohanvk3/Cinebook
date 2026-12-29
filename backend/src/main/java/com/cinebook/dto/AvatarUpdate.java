package com.cinebook.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AvatarUpdate(@NotNull @Size(max = 65536) String avatar) {}
