package com.cinebook.entity;

public record ImportedMovie(
    int tmdbId,
    String title,
    String genre,
    String language,
    int minutes,
    String story,
    String director,
    String actors,
    String poster,
    String trailer,
    double score,
    int votes,
    String portraits) {}
