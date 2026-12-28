package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Result")
public record TmdbResult(int id, String title, String release, String poster) {}
