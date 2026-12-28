package com.cinebook.service;

import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.cinebook.dto.MovieReview;
import com.cinebook.repository.CatalogRepository;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogService {

  private final CatalogRepository repository;

  private final CatalogCache cache;

  CatalogService(CatalogRepository repository, CatalogCache cache) {
    this.cache = cache;
    this.repository = repository;
  }

  public List<?> movies() {
    return cache.get("movies", () -> repository.movies());
  }

  public List<?> theatres() {
    return cache.get("theatres", () -> repository.theatres());
  }

  public List<?> shows(Integer movie, Integer theatre, String city) {
    return repository.shows(movie, theatre, city);
  }

  public Map<?, ?> show(int id) {
    return repository.show(id).stream()
        .findFirst()
        .orElseThrow(
            () -> new ResponseStatusException(NOT_FOUND, "This show is no longer available"));
  }

  public List<Integer> saved(Principal p) {
    return repository.savedMovies(Integer.valueOf(p.getName()));
  }

  public void save(Principal p, int movie) {
    repository.saveMovie(Integer.valueOf(p.getName()), movie);
  }

  public void remove(Principal p, int movie) {
    repository.removeMovie(Integer.valueOf(p.getName()), movie);
  }

  public List<?> reviews(int movie) {
    return repository.reviews(movie);
  }

  public void review(int movie, Principal p, MovieReview r) {
    repository.saveReview(Integer.valueOf(p.getName()), movie, r.score(), r.body().strip());
  }
}
