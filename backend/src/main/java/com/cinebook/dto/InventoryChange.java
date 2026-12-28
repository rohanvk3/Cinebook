package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Change")
public record InventoryChange(int price, int units, boolean active) {}
