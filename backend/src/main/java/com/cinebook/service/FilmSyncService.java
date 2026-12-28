package com.cinebook.service;

import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

import com.cinebook.repository.TmdbRepository;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FilmSyncService {

  private final TmdbService tmdb;
  private final TmdbRepository repository;
  private final AtomicBoolean running = new AtomicBoolean();

  FilmSyncService(TmdbService tmdb, TmdbRepository repository) {
    this.tmdb = tmdb;
    this.repository = repository;
  }

  public Map<String, Object> status() {
    var row = repository.syncStatus();
    row.put("configured", tmdb.configured());
    row.put("running", running.get());
    return row;
  }

  public Map<String, Object> schedule(boolean enabled) {
    if (enabled) checkKey();
    repository.schedule(enabled);
    return status();
  }

  public Map<String, Object> trigger() {
    checkKey();
    if (!running.get()) repository.requestSync();
    return status();
  }

  private void checkKey() {
    if (!tmdb.configured())
      throw new ResponseStatusException(
          SERVICE_UNAVAILABLE, "Configure the TMDB read token first.");
  }

  @Scheduled(fixedDelay = 4000, initialDelay = 4000)
  void tick() {
    if (!tmdb.configured() || !running.compareAndSet(false, true)) return;
    try {
      if (repository.claimSync() == 0) return;
      String summary;
      try {
        summary = sync();
      } catch (RuntimeException error) {
        summary = "Sync interrupted. Check TMDB credentials and network, then retry.";
      }
      repository.finishSync(summary);
    } finally {
      running.set(false);
    }
  }

  // Staff control scheduling, certification, titles, artwork and runtime.
  private String sync() {
    int added = 0, refreshed = 0, skipped = 0;
    var list =
        tmdb.get("/movie/now_playing?region={country}&language=en-US&page=1", "IN")
            .required("results");
    if (!list.isArray()) throw new IllegalArgumentException();
    for (var item : list) {
      int id = item.path("id").asInt();
      if (id < 1 || item.path("adult").asBoolean()) {
        skipped++;
        continue;
      }
      if (repository.updateRating(
              item.path("vote_average").asDouble(), item.path("vote_count").asInt(), id)
          > 0) {
        refreshed++;
        continue;
      }
      try {
        tmdb.add(id);
        added++;
      } catch (ResponseStatusException e) {
        if (e.getStatusCode().value() >= 500) throw e;
        skipped++;
      }
    }
    return (added + " added · " + refreshed + " ratings updated · " + skipped + " skipped");
  }
}
