package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name = "Selection")
public record SeatSelection(List<String> seats, String layout) {}
