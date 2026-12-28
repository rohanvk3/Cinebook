package com.cinebook.controller;

import com.cinebook.service.FilmSyncService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/tmdb/sync")
@Tag(name = "film-sync")
public class FilmSyncController {
  private final FilmSyncService service;

  public FilmSyncController(FilmSyncService service) {
    this.service = service;
  }

  @GetMapping
  public Map<String, Object> status() {
    return service.status();
  }

  @PutMapping
  public Map<String, Object> schedule(@RequestParam boolean enabled) {
    return service.schedule(enabled);
  }

  @PostMapping
  public Map<String, Object> trigger() {
    return service.trigger();
  }
}
