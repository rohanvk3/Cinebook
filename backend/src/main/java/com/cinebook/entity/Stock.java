package com.cinebook.entity;

public record Stock(
    String item,
    int units,
    int price,
    boolean active,
    int held,
    int sold,
    Integer own,
    Integer oldPrice) {}
