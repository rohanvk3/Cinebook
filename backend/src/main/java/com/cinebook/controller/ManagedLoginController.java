package com.cinebook.controller;

import com.cinebook.dto.SessionExchange;
import com.cinebook.service.ManagedLoginService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/identity")
public class ManagedLoginController {
  private final ManagedLoginService service;

  public ManagedLoginController(ManagedLoginService service) {
    this.service = service;
  }

  @GetMapping
  public Map<String, String> options() {
    return service.options();
  }

  @PostMapping("/session")
  public Map<String, String> exchange(
      @RequestBody @Valid SessionExchange input, HttpServletRequest req, HttpServletResponse res) {
    return service.exchange(input, req, res);
  }
}
