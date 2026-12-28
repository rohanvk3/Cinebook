package com.cinebook.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ScreenLayoutRepository {
  private final JdbcTemplate db;

  public ScreenLayoutRepository(JdbcTemplate db) {
    this.db = db;
  }

  public List<Map<String, Object>> sampleScreens() {
    return db.queryForList(
        """
        select t.id,t.name,n.screen from theatres t cross join generate_series(1,12) n(screen)
        where not exists (select 1 from screen_maps m where m.theatre=t.id and m.screen=n.screen)
        order by t.id,n.screen
        """);
  }

  public int install(int theatre, int screen, String layout, int capacity) {
    return db.update(
        """
        insert into screen_maps(theatre,screen,layout,capacity) values(?,?,?,?)
        on conflict do nothing
        """,
        theatre,
        screen,
        layout,
        capacity);
  }

  public List<Map<String, Object>> lockUnconfiguredShows(int theatre, int screen, String original) {
    return db.queryForList(
        """
        select id from shows where theatre=? and screen=? and starts>now()
        and layout=? order by id for update
        """,
        theatre,
        screen,
        original);
  }

  public int applySample(String layout, int capacity, int theatre, int screen, String original) {
    return db.update(
        """
        update shows s set layout=?,capacity=? where theatre=? and screen=? and starts>now()
        and layout=? and not exists (select 1 from reservations r where r.showing=s.id
          and (r.confirmed is not null or r.expires>clock_timestamp()))
        """,
        layout,
        capacity,
        theatre,
        screen,
        original);
  }

  public List<String> findLayout(int theatre, int screen) {
    return db.queryForList(
        "select layout from screen_maps where theatre=? and screen=?",
        String.class,
        theatre,
        screen);
  }

  public List<Map<String, Object>> lockTheatre(int theatre) {
    return db.queryForList("select id from theatres where id=? for update", theatre);
  }

  public int save(int theatre, int screen, String layout, int capacity) {
    return db.update(
        "insert into screen_maps values(?,?,?,?) on conflict(theatre,screen) do update set"
            + " layout=excluded.layout,capacity=excluded.capacity",
        theatre,
        screen,
        layout,
        capacity);
  }

  public List<Map<String, Object>> lockUpcoming(int theatre, int screen) {
    return db.queryForList(
        "select id from shows where theatre=? and screen=? and starts>now() order by id for update",
        theatre,
        screen);
  }

  public int applyToEmptyShows(String layout, int capacity, int theatre, int screen) {
    return db.update(
        """
        update shows s set layout=?,capacity=? where theatre=? and screen=? and starts>now()
        and not exists(select 1 from reservations r where r.showing=s.id and (confirmed is not null or expires>clock_timestamp()))
        """,
        layout,
        capacity,
        theatre,
        screen);
  }
}
