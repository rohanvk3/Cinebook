package com.cinebook.entity;

import java.sql.Timestamp;

public record Screening(
    int movie, int theatre, int screen, Timestamp starts, int price, String format) {}
