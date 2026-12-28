package com.cinebook.controller;

import com.cinebook.service.RefundService;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RefundController {
  private final RefundService service;

  public RefundController(RefundService service) {
    this.service = service;
  }

  @GetMapping("/api/refunds")
  public List<?> own(Principal p) {
    return service.own(p);
  }

  @GetMapping("/api/admin/refunds")
  public List<?> all() {
    return service.all();
  }

  @PostMapping("/api/admin/refunds/{id}/retry")
  public void retry(@PathVariable UUID id) {
    service.retry(id);
  }
}
