package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Item")
public record InventoryItem(
    String id,
    String name,
    String category,
    int price,
    int available,
    int held,
    int sold,
    int units,
    boolean active) {}
