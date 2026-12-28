package com.cinebook.service;

import com.cinebook.repository.AuditRepository;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

  private final AuditRepository repository;
  private final CatalogCache cache;

  AuditService(AuditRepository repository, CatalogCache cache) {
    this.repository = repository;
    this.cache = cache;
  }

  public Map<String, Object> events(long before, boolean failures) {
    var rows = repository.events(before, failures);
    return Map.of(
        "items",
        rows.subList(0, Math.min(20, rows.size())),
        "hasMore",
        rows.size() > 20,
        "cache",
        cache.stats());
  }
}
