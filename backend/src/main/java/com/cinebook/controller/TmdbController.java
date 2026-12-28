package com.cinebook.controller;

import com.cinebook.dto.TmdbResult;
import com.cinebook.service.TmdbService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/tmdb")
public class TmdbController {
  private final TmdbService service;

  public TmdbController(TmdbService service) {
    this.service = service;
  }

  @GetMapping("/search")
  public List<TmdbResult> search(@RequestParam String q) {
    return service.search(q);
  }

  @PostMapping("/{id}/portraits")
  public void refreshPhotos(@PathVariable int id) {
    service.refreshPhotos(id);
  }

  @PostMapping("/{id}")
  public Map<?, ?> add(@PathVariable int id) {
    return service.add(id);
  }
}
