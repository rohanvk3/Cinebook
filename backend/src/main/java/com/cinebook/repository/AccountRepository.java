package com.cinebook.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {
  private final JdbcTemplate db;

  public AccountRepository(JdbcTemplate db) {
    this.db = db;
  }

  public List<String> attemptSignup(String email) {
    return db.queryForList(
        """
        update signup_codes set tries=tries+1 where email=? and tries<5 and issued>clock_timestamp()-interval '10 minutes'
        returning digest
        """,
        String.class,
        email);
  }

  public int consumeSignupCode(String email) {
    return db.update("delete from signup_codes where email=?", email);
  }

  public int register(String email, String name, String password) {
    return db.update(
        "insert into users(email,name,password,verified_at) values(?,?,?,now()) on conflict do"
            + " nothing",
        email,
        name,
        password);
  }

  public List<Map<String, Object>> findCredentials(String email) {
    return db.queryForList("select id,role,token_version,password from users where email=?", email);
  }

  public Map<String, Object> profile(int user) {
    return db.queryForMap(
        "select name,email,role,owner_theatre,avatar,verified_at is not null as verified"
            + " from users where id=?",
        user);
  }

  public int changeName(String name, int user) {
    return db.update("update users set name=? where id=?", name, user);
  }

  public void changeAvatar(String avatar, int user) {
    db.update("update users set avatar=? where id=?", avatar, user);
  }
}
