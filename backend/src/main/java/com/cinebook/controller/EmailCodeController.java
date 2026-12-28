package com.cinebook.controller;

import com.cinebook.dto.EmailCodeAttempt;
import com.cinebook.dto.EmailCodeRequest;
import com.cinebook.service.EmailCodeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/otp")
public class EmailCodeController {
  private final EmailCodeService service;

  public EmailCodeController(EmailCodeService service) {
    this.service = service;
  }

  @GetMapping("/enabled")
  public boolean enabled() {
    return service.enabled();
  }

  @PostMapping("/request")
  public Map<String, String> request(
      @Valid @RequestBody EmailCodeRequest r, HttpServletRequest http) {
    return service.request(r, http);
  }

  @PostMapping("/verify")
  public ResponseEntity<?> verify(
      @Valid @RequestBody EmailCodeAttempt a, HttpServletRequest req, HttpServletResponse res) {
    return service.verify(a, req, res);
  }
}
