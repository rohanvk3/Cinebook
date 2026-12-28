package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

@Schema(name = "Extras")
public record BookingExtras(int combo, String code, Map<String, Integer> items) {}
