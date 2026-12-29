package com.cinebook.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OwnerRepository {
  private final JdbcTemplate db;

  public OwnerRepository(JdbcTemplate db) {
    this.db = db;
  }

  public List<Map<String, Object>> listOwners() {
    return db.queryForList(
        "select u.id,u.name,u.email,t.name as cinema,t.city from users u join theatres t on"
            + " u.owner_theatre=t.id where role='OWNER' order by t.name,u.name");
  }

  public int assign(int theatre, String email) {
    return db.update(
        """
        update users set role='OWNER',owner_theatre=?,token_version=token_version+1
        where email=? and role='CUSTOMER' and verified_at is not null
          and email not like '%@cine.test' and exists (select from theatres where id=?)
        """,
        theatre, email, theatre);
  }

  public int revoke(int user) {
    return db.update(
        "update users set role='CUSTOMER',owner_theatre=null,token_version=token_version+1 where"
            + " id=? and role='OWNER' and email<>'owner@cine.test'",
        user);
  }

  public List<Integer> ownedTheatre(int user) {
    return db.queryForList(
        "select owner_theatre from users where id=? and role='OWNER' for share",
        Integer.class,
        user);
  }
}
