package com.cinebook.service;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import com.cinebook.repository.SessionRepository;
import com.cinebook.security.SecurityConfig;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SessionService {

  private static final SecureRandom RANDOM = new SecureRandom();
  private final SessionRepository repository;
  private final SecurityConfig security;
  private final boolean secure;

  SessionService(
      SessionRepository repository,
      SecurityConfig security,
      @Value("${cinebook.ui-origin}") String origin) {
    this.repository = repository;
    this.security = security;
    secure = origin.startsWith("https://");
  }

  private static String secret() {
    byte[] random = new byte[32];
    RANDOM.nextBytes(random);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(random);
  }

  private static byte[] digest(String secret) {
    try {
      return MessageDigest.getInstance("SHA-256")
          .digest(secret.getBytes(java.nio.charset.StandardCharsets.US_ASCII));
    } catch (NoSuchAlgorithmException impossible) {
      throw new IllegalStateException(impossible);
    }
  }

  // Separate cookie per sign-in so an owner tab never refreshes into a customer session.
  private void cookie(HttpServletResponse response, UUID sid, String value, Duration lifetime) {
    var cookie =
        ResponseCookie.from("cb_" + sid, value)
            .httpOnly(true)
            .secure(secure)
            .sameSite("Strict")
            .path("/api/public/session/refresh")
            .maxAge(lifetime)
            .build();
    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
  }

  @Transactional
  public Map<String, String> create(
      Map<String, Object> user, HttpServletRequest req, HttpServletResponse res) {
    UUID id = UUID.randomUUID();
    String value = secret();
    repository.insert(id, (int) user.get("id"), (int) user.get("token_version"), digest(value));
    cookie(res, id, value, Duration.ofDays(7));
    req.setAttribute("actor", user.get("id"));
    return Map.of("token", security.issue(user, id), "session", id.toString());
  }

  @Transactional
  public Map<String, String> rotate(UUID sid, HttpServletRequest req, HttpServletResponse res) {
    String presented =
        Arrays.stream(Optional.ofNullable(req.getCookies()).orElse(new Cookie[0]))
            .filter(c -> c.getName().equals("cb_" + sid))
            .map(Cookie::getValue)
            .findFirst()
            .orElse("");
    if (presented.length() != 43) throw expired();
    String value = secret();
    // The old hash is part of the UPDATE predicate. Only one concurrent rotation can win.
    var users = repository.rotate(digest(value), sid, digest(presented));
    if (users.isEmpty()) throw expired();
    var user = users.get(0);
    cookie(res, sid, value, Duration.ofSeconds(((Number) user.get("remaining")).longValue()));
    req.setAttribute("actor", user.get("id"));
    return Map.of("token", security.issue(user, sid), "session", sid.toString());
  }

  private ResponseStatusException expired() {
    return new ResponseStatusException(UNAUTHORIZED, "Session expired. Please sign in again.");
  }

  @Transactional
  public void end(UUID sid, int user, boolean everywhere, HttpServletResponse response) {
    if (everywhere) {
      repository.incrementVersion(user);
      repository.revokeAll(user);
    } else {
      repository.revoke(sid, user);
    }
    cookie(response, sid, "", Duration.ZERO);
  }
}
