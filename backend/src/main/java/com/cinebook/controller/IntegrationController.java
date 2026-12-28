package com.cinebook.controller;

import com.cinebook.service.IntegrationService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/integrations")
public class IntegrationController {
  private final IntegrationService service;

  public IntegrationController(IntegrationService service) {
    this.service = service;
  }

  @GetMapping
  public Map<String, Object> status() {
    return service.status();
  }

  @PostMapping("/check")
  public Map<String, String> check() {
    return service.check();
  }
}
