package com.cinebook.repository;

import java.util.Objects;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Repository;

@Repository
public class DemoRepository {
  private final JdbcTemplate db;

  public DemoRepository(JdbcTemplate db) {
    this.db = db;
  }

  public int seedAudience() {
    return db.update(
        "insert into users(email,name) values ('sample@cine.test','Sample audience') on conflict do"
            + " nothing;");
  }

  public int seedOwner(String password) {
    return db.update(
        """
        insert into users(email,name,password,role,owner_theatre)
        select 'owner@cine.test','Cinema Owner',?,'OWNER',id from theatres
        where name='Cinehouse Z Square' on conflict do nothing
        """,
        password);
  }

  public int seedLocalUser(String email, String name, String password, String role) {
    return db.update(
        "insert into users(email,name,password,role) values(?,?,?,?) on conflict do nothing",
        email,
        name,
        password,
        role);
  }

  public Boolean canInstall() {
    return db.queryForObject(
        """
        select exists(select 1 from demo_days) or
          (not exists(select 1 from movies) and not exists(select 1 from theatres))
        """,
        Boolean.class);
  }

  public int claimEdition() {
    return db.update(
        """
        insert into demo_editions(edition) values (date '2026-12-28') on conflict do nothing
        """);
  }

  public Boolean needsShows() {
    return db.queryForObject(
        """
        select not exists(select 1 from demo_days where day=(now() at time zone 'Asia/Kolkata')::date+6)
        """,
        Boolean.class);
  }

  public void populate(boolean installEdition) {
    var scripts = new ResourceDatabasePopulator();
    if (installEdition) scripts.addScript(new ClassPathResource("db/december-2026.sql"));
    scripts.addScript(new ClassPathResource("db/demo.sql"));
    scripts.setSqlScriptEncoding("UTF-8");
    scripts.execute(Objects.requireNonNull(db.getDataSource()));
  }

  public Boolean hasSampleDays() {
    return db.queryForObject("select exists(select 1 from demo_days)", Boolean.class);
  }

  public Boolean hasLocalUsers() {
    return db.queryForObject(
        "select exists(select 1 from users where email in"
            + " ('admin@cine.test','rohan@cine.test','sample@cine.test','owner@cine.test'))",
        Boolean.class);
  }
}
