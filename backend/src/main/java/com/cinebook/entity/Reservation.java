package com.cinebook.entity;

import java.util.UUID;

public record Reservation(
    UUID id, int customer, int showing, String labels, int subtotal, int fee) {}
