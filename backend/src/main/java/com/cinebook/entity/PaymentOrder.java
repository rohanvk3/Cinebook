package com.cinebook.entity;

import java.util.UUID;

public record PaymentOrder(String orderId, UUID booking, int payer, int showing, int paise) {}
