package com.cinebook.controller;

import com.cinebook.service.AnalyticsService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AnalyticsController {
  private final AnalyticsService service;

  public AnalyticsController(AnalyticsService service) {
    this.service = service;
  }

  @GetMapping("/api/admin/analytics")
  public Map<String, Object> report(
      @RequestParam(defaultValue = "7") int days, @RequestParam(required = false) Integer theatre) {
    return service.report(days, theatre);
  }
}
