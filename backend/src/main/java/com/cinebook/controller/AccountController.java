package com.cinebook.controller;

import com.cinebook.dto.AvatarUpdate;
import com.cinebook.dto.LoginRequest;
import com.cinebook.dto.ProfileUpdate;
import com.cinebook.dto.RegistrationRequest;
import com.cinebook.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AccountController {
  private final AccountService service;

  public AccountController(AccountService service) {
    this.service = service;
  }

  @GetMapping("/public/google")
  public boolean google(
      @Value("${spring.security.oauth2.client.registration.google.client-id}") String id) {
    return service.google(id);
  }

  @PostMapping("/public/login")
  public ResponseEntity<?> login(
      @Valid @RequestBody LoginRequest input, HttpServletRequest req, HttpServletResponse res) {
    return service.login(input, req, res);
  }

  @PostMapping("/public/admin-login")
  public ResponseEntity<?> admin(
      @Valid @RequestBody LoginRequest input, HttpServletRequest req, HttpServletResponse res) {
    return service.admin(input, req, res);
  }

  @PostMapping("/public/owner-login")
  public ResponseEntity<?> owner(
      @Valid @RequestBody LoginRequest input, HttpServletRequest req, HttpServletResponse res) {
    return service.owner(input, req, res);
  }

  @PostMapping("/public/register")
  public ResponseEntity<?> register(
      @Valid @RequestBody RegistrationRequest input,
      HttpServletRequest req,
      HttpServletResponse res) {
    return service.register(input, req, res);
  }

  @GetMapping("/me")
  public Map<String, Object> me(Principal p) {
    return service.me(p);
  }

  @PutMapping("/me")
  public Map<String, Object> edit(Principal p, @RequestBody @Valid ProfileUpdate input) {
    return service.edit(p, input);
  }

  @PutMapping("/me/avatar")
  public Map<String, Object> avatar(Principal p, @RequestBody @Valid AvatarUpdate input) {
    return service.changeAvatar(p, input);
  }
}
