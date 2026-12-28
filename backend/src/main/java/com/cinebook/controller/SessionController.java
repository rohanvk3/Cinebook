package com.cinebook.controller;

import com.cinebook.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SessionController {

  private final SessionService sessions;

  SessionController(SessionService sessions) {
    this.sessions = sessions;
  }

  // The custom header forces a CORS preflight. The secret is only in an HttpOnly cookie.
  @PostMapping("/public/session/refresh")
  public Map<String, String> refresh(
      @RequestHeader("X-CineBook-Session") UUID id,
      HttpServletRequest req,
      HttpServletResponse res) {
    return sessions.rotate(id, req, res);
  }

  @PostMapping("/session/logout")
  public void logout(@AuthenticationPrincipal Jwt jwt, HttpServletResponse res) {
    sessions.end(
        UUID.fromString(jwt.getClaimAsString("sid")),
        Integer.parseInt(jwt.getSubject()),
        false,
        res);
  }

  @PostMapping("/session/logout-all")
  public void logoutAll(@AuthenticationPrincipal Jwt jwt, HttpServletResponse res) {
    sessions.end(
        UUID.fromString(jwt.getClaimAsString("sid")),
        Integer.parseInt(jwt.getSubject()),
        true,
        res);
  }
}
