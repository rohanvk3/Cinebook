package com.cinebook.entity;

import java.util.UUID;

public record Refund(UUID id, String payment, int paise, String providerId, int attempts) {}
