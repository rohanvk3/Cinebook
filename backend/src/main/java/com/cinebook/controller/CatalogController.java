package com.cinebook.controller;

import com.cinebook.dto.MovieReview;
import com.cinebook.service.CatalogService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogController {
  private final CatalogService service;

  public CatalogController(CatalogService service) {
    this.service = service;
  }

  @GetMapping("/public/movies")
  public List<?> movies() {
    return service.movies();
  }

  @GetMapping("/public/theatres")
  public List<?> theatres() {
    return service.theatres();
  }

  @GetMapping("/public/shows")
  public List<?> shows(
      @RequestParam(required = false) Integer movie,
      @RequestParam(required = false) Integer theatre,
      @RequestParam(required = false) String city) {
    return service.shows(movie, theatre, city);
  }

  @GetMapping("/public/shows/{id}")
  public Map<?, ?> show(@PathVariable int id) {
    return service.show(id);
  }

  @GetMapping("/saved")
  public List<Integer> saved(Principal p) {
    return service.saved(p);
  }

  @PutMapping("/saved/{movie}")
  public void save(Principal p, @PathVariable int movie) {
    service.save(p, movie);
  }

  @DeleteMapping("/saved/{movie}")
  public void remove(Principal p, @PathVariable int movie) {
    service.remove(p, movie);
  }

  @GetMapping("/public/movies/{movie}/reviews")
  public List<?> reviews(@PathVariable int movie) {
    return service.reviews(movie);
  }

  @PutMapping("/movies/{movie}/review")
  public void review(@PathVariable int movie, Principal p, @Valid @RequestBody MovieReview r) {
    service.review(movie, p, r);
  }
}
