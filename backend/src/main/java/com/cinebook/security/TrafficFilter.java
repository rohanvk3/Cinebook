package com.cinebook.security;

import com.cinebook.service.ApiTraffic;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

public class TrafficFilter extends OncePerRequestFilter {

  private final ApiTraffic traffic;

  public TrafficFilter(ApiTraffic traffic) {
    this.traffic = traffic;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    UUID id = UUID.randomUUID();
    long start = System.nanoTime();
    int status = 500;
    res.setHeader("X-Request-Id", id.toString());
    try (var scope = MDC.putCloseable("trace", id.toString())) {
      if (traffic.allow(req, res)) {
        chain.doFilter(req, res);
      } else {
        res.setStatus(429);
        res.setContentType("application/json");
        res.getWriter()
            .write("{\"message\":\"Too many requests. Please wait a minute before retrying.\"}");
      }
      status = res.getStatus();
    } finally {
      traffic.record(req, id, status, (System.nanoTime() - start) / 1000000);
    }
  }
}
