package com.cinebook.service;

import com.cinebook.repository.AuditRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Objects;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.HandlerMapping;

@Service
public class ApiTraffic {

  private static final Logger log = LoggerFactory.getLogger(ApiTraffic.class);
  private final AuditRepository repository;
  private final int authLimit, apiLimit;

  public ApiTraffic(
      AuditRepository repository,
      @Value("${cinebook.auth-limit}") int authLimit,
      @Value("${cinebook.api-limit}") int apiLimit) {
    this.repository = repository;
    this.authLimit = authLimit;
    this.apiLimit = apiLimit;
  }

  public boolean allow(HttpServletRequest request, HttpServletResponse response) {
    String path = request.getServletPath();
    boolean sensitive =
        path.matches(
            "/api/public/(login|register|admin-login|owner-login|identity/session|otp/(request|verify))");
    int limit = sensitive ? authLimit : apiLimit;
    // Rate counters are shared across JVMs, independent of booking transactions.
    var row = repository.requestWindow(request.getRemoteAddr(), sensitive ? "identity" : "general");
    int used = (int) row.get("hits");
    response.setIntHeader("X-RateLimit-Limit", limit);
    response.setIntHeader("X-RateLimit-Remaining", Math.max(0, limit - used));
    if (used <= limit) return true;
    response.setIntHeader("Retry-After", (int) row.get("retry"));
    return false;
  }

  public void record(HttpServletRequest req, UUID id, int status, long elapsed) {
    String method = req.getMethod();
    String route =
        Objects.toString(
            req.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE),
            safeRoute(req.getServletPath()));
    String path = req.getServletPath();
    var auth = SecurityContextHolder.getContext().getAuthentication();
    Object actor =
        auth instanceof JwtAuthenticationToken jwt
            ? Integer.valueOf(jwt.getName())
            : req.getAttribute("actor");
    String event = eventName(status, path);
    log.atInfo()
        .addKeyValue("request_id", id)
        .addKeyValue("action", "GET".equals(method) && status < 400 ? "READ" : event)
        .addKeyValue("method", method)
        .addKeyValue("route", route)
        .addKeyValue("status", status)
        .addKeyValue("duration_ms", elapsed)
        .log("cinebook.request");
    // Never persist raw URLs, query strings, credentials, request bodies or ticket IDs.
    if (status == 429 || (status < 400 && ("GET".equals(method) || "HEAD".equals(method)))) return;
    try {
      repository.record(id, actor, event, method, route, status);
    } catch (org.springframework.dao.DataAccessException ex) {
      log.error("Failed to persist audit event for request {}", id);
    }
  }

  private static String safeRoute(String path) {
    // Security may reject a request before Spring MVC resolves a route template.
    return switch (path) {
      case "/api/me",
          "/api/saved",
          "/api/bookings",
          "/api/admin/audit",
          "/api/public/login",
          "/api/public/admin-login",
          "/api/public/owner-login",
          "/api/public/register",
          "/api/public/identity/session",
          "/api/public/otp/request",
          "/api/public/session/refresh" ->
          path;
      default -> path.startsWith("/api/admin/") ? "/api/admin/**" : "/api/**";
    };
  }

  private static String eventName(int status, String path) {
    if (status == 429) return "RATE_LIMITED";
    if (status == 401 || status == 403) return "ACCESS_DENIED";
    if (status >= 400) return "REJECTED";
    if (path.startsWith("/api/admin/")) return "ADMIN_CHANGE";
    if (path.contains("/otp/")) return "EMAIL_CODE";
    if (path.endsWith("/confirm")) return "BOOKING_CONFIRMED";
    if (path.endsWith("/cancel")) return "BOOKING_CANCELLED";
    return switch (path) {
      case "/api/public/register" -> "SIGNUP_VERIFIED";
      case "/api/public/identity/session" -> "MANAGED_SIGN_IN";
      case "/api/public/session/refresh" -> "SESSION_REFRESHED";
      case "/api/session/logout-all" -> "LOGOUT_ALL";
      case "/api/session/logout" -> "LOGOUT";
      case "/api/public/login", "/api/public/admin-login", "/api/public/owner-login" -> "SIGN_IN";
      default -> "API_CHANGE";
    };
  }

  @Scheduled(fixedDelay = 3600000, initialDelay = 60000)
  public void expire() {
    repository.expireSignIns();
    repository.expireCodeLimits();
    repository.expireWindows();
    repository.expireCodes();
    repository.expireSessions();
    repository.expireEvents();
  }
}
