package com.cinebook.repository;

import com.cinebook.entity.ImportedMovie;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TmdbRepository {
  private final JdbcTemplate db;

  public TmdbRepository(JdbcTemplate db) {
    this.db = db;
  }

  public Map<String, Object> syncStatus() {
    return db.queryForMap("select enabled,last_run,summary,requested from tmdb_sync where id=1");
  }

  public int schedule(boolean enabled) {
    return db.update(
        """
        update tmdb_sync set enabled=?, requested=requested or
        (? and not enabled and (last_run is null or last_run<now()-interval '24 hours'))
        where id=1
        """,
        enabled,
        enabled);
  }

  public int requestSync() {
    return db.update("update tmdb_sync set requested=true where id=1");
  }

  public int claimSync() {
    return db.update(
        """
        update tmdb_sync set requested=false where id=1 and
        (requested or (enabled and (last_run is null or last_run<now()-interval '24 hours')))
        """);
  }

  public int finishSync(String summary) {
    return db.update("update tmdb_sync set last_run=now(),summary=? where id=1", summary);
  }

  public int updateRating(double score, int votes, int tmdbId) {
    return db.update(
        "update movies set seed_score=?,votes=? where tmdb_id=?", score, votes, tmdbId);
  }

  public List<Map<String, Object>> findMovie(int tmdbId) {
    return db.queryForList("select id from movies where tmdb_id=?", tmdbId);
  }

  public int updatePortraits(String portraits, int tmdbId) {
    return db.update("update movies set portraits=? where tmdb_id=?", portraits, tmdbId);
  }

  public List<Map<String, Object>> insertMovie(ImportedMovie movie) {
    return db.queryForList(
        """
        insert into movies(tmdb_id,title,genre,language,minutes,story,art,certificate,director,actors,poster,trailer,seed_score,votes,portraits)
        values(?,?,?,?,?,?,2,'Unrated',?,?,nullif(?,''),?,?,?,?) on conflict do nothing returning *
        """,
        movie.tmdbId(),
        movie.title(),
        movie.genre(),
        movie.language(),
        movie.minutes(),
        movie.story(),
        movie.director(),
        movie.actors(),
        movie.poster(),
        movie.trailer(),
        movie.score(),
        movie.votes(),
        movie.portraits());
  }
}
