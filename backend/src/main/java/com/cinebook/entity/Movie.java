package com.cinebook.entity;

public record Movie(
    String title,
    String genre,
    String language,
    int minutes,
    String story,
    int art,
    String certificate,
    String director,
    String actors,
    String poster,
    String trailer) {}
