package com.cinebook.service;

import com.cinebook.repository.CatalogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Supplier;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import redis.clients.jedis.JedisPooled;

@Service
public class CatalogCache {

  private final CatalogRepository repository;
  private final ObjectMapper json;
  private final JedisPooled redis;
  private final LongAdder hits = new LongAdder(),
      misses = new LongAdder(),
      fallbacks = new LongAdder();
  private volatile long retryAfter;

  CatalogCache(
      CatalogRepository repository, ObjectMapper json, @Value("${cinebook.redis-url}") String url) {
    this.repository = repository;
    this.json = json;
    this.redis = url.isBlank() ? null : new JedisPooled(URI.create(url), 350);
  }

  // Only public films and theatres belong here. Seats, bookings and payment data never do.
  List<?> get(String resource, Supplier<List<?>> load) {
    if (redis == null || System.currentTimeMillis() < retryAfter) return load.get();
    String revision = repository.revision();
    String key = "cinebook:v8:" + revision + ":" + resource;
    try {
      String value = redis.get(key);
      if (value != null) {
        var result = json.readValue(value, List.class);
        hits.increment();
        return result;
      }
    } catch (Exception e) {
      offline();
      return load.get();
    }
    misses.increment();
    List<?> result = load.get();
    try {
      String data = json.writeValueAsString(result);
      if (data.length() <= 4_000_000) redis.setex(key, 30, data);
    } catch (Exception e) {
      offline();
    }
    return result;
  }

  private void offline() {
    fallbacks.increment();
    retryAfter = System.currentTimeMillis() + 15000;
    LoggerFactory.getLogger(CatalogCache.class)
        .warn("Catalogue cache unavailable. Serving database results for 15 seconds.");
  }

  public Map<String, Object> stats() {
    return Map.of(
        "mode",
        redis == null
            ? "PostgreSQL"
            : System.currentTimeMillis() < retryAfter ? "PostgreSQL fallback" : "Redis",
        "hits",
        hits.sum(),
        "misses",
        misses.sum(),
        "fallbacks",
        fallbacks.sum());
  }

  @PreDestroy
  void close() {
    if (redis != null) redis.close();
  }
}
