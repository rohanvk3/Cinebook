package com.cinebook.controller;

import com.cinebook.dto.ScreenPlan;
import com.cinebook.service.ScreenLayoutService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/layouts/{theatre}/{screen}")
public class ScreenLayoutController {
  private final ScreenLayoutService service;

  public ScreenLayoutController(ScreenLayoutService service) {
    this.service = service;
  }

  @GetMapping
  public ScreenPlan get(@PathVariable int theatre, @PathVariable int screen) {
    return service.get(theatre, screen);
  }

  @PutMapping
  public Map<?, ?> update(
      @PathVariable int theatre, @PathVariable int screen, @RequestBody ScreenPlan plan) {
    return service.update(theatre, screen, plan);
  }
}
