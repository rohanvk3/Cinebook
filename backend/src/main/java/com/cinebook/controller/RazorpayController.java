package com.cinebook.controller;

import com.cinebook.service.RazorpayService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RazorpayController {
  private final RazorpayService service;

  public RazorpayController(RazorpayService service) {
    this.service = service;
  }

  @PostMapping("/api/holds/{id}/order")
  public Map<?, ?> create(@PathVariable UUID id, Principal principal) {
    return service.create(id, principal);
  }

  @GetMapping("/api/admin/payments")
  public List<?> payments() {
    return service.payments();
  }

  @PostMapping("/api/holds/{id}/simulate-failure")
  public Map<?, ?> failed(@PathVariable UUID id, Principal principal) {
    return service.failed(id, principal);
  }
}
