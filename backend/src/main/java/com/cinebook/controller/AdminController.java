package com.cinebook.controller;

import com.cinebook.dto.MovieRequest;
import com.cinebook.dto.ShowBatchRequest;
import com.cinebook.dto.ShowRequest;
import com.cinebook.dto.TheatreRequest;
import com.cinebook.service.AdminService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
  private final AdminService service;

  public AdminController(AdminService service) {
    this.service = service;
  }

  @PostMapping("/theatres")
  public Map<?, ?> theatre(@Valid @RequestBody TheatreRequest t) {
    return service.theatre(t);
  }

  @PutMapping("/theatres/{id}")
  public void editTheatre(@PathVariable int id, @Valid @RequestBody TheatreRequest t) {
    service.editTheatre(id, t);
  }

  @DeleteMapping("/theatres/{id}")
  public void removeTheatre(@PathVariable int id) {
    service.removeTheatre(id);
  }

  @PostMapping("/movies")
  public Map<?, ?> movie(@Valid @RequestBody MovieRequest m) {
    return service.movie(m);
  }

  @PutMapping("/movies/{id}")
  public Map<?, ?> editMovie(@PathVariable int id, @Valid @RequestBody MovieRequest m) {
    return service.editMovie(id, m);
  }

  @DeleteMapping("/movies/{id}")
  public void removeMovie(@PathVariable int id) {
    service.removeMovie(id);
  }

  @PostMapping("/shows/batch")
  public List<Map<?, ?>> batch(@RequestBody @Valid ShowBatchRequest input) {
    return service.batch(input);
  }

  @PostMapping("/shows")
  public Map<?, ?> show(@Valid @RequestBody ShowRequest s) {
    return service.show(s);
  }

  @DeleteMapping("/shows/{id}")
  public void remove(@PathVariable int id) {
    service.remove(id);
  }

  @GetMapping("/overview")
  public Map<?, ?> overview() {
    return service.overview();
  }

  @GetMapping("/tickets/{id}")
  public Map<?, ?> inspect(@PathVariable UUID id) {
    return service.inspect(id);
  }

  @PostMapping("/tickets/{id}/admit")
  public Map<?, ?> admit(@PathVariable UUID id) {
    return service.admit(id);
  }
}
