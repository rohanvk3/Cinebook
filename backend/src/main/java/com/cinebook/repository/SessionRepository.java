package com.cinebook.repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SessionRepository {
  private final JdbcTemplate db;

  public SessionRepository(JdbcTemplate db) {
    this.db = db;
  }

  public Boolean isActive(int user, int version, UUID id) {
    return db.queryForObject(
        "select exists(select 1 from users u join login_sessions s on s.account=u.id and"
            + " s.token_version=u.token_version where u.id=? and u.token_version=? and s.id=? and"
            + " s.expires>now())",
        Boolean.class,
        user,
        version,
        id);
  }

  public int createGoogleAccount(String email, String name, String subject) {
    return db.update(
        "insert into users(email,name,google_id,verified_at) values(?,?,?,now()) on conflict do"
            + " nothing",
        email,
        name,
        subject);
  }

  public List<Map<String, Object>> findGoogleAccount(String subject) {
    return db.queryForList("select id,role,token_version from users where google_id=?", subject);
  }

  public int insert(UUID id, int user, int version, byte[] digest) {
    return db.update(
        "insert into login_sessions(id,account,token_version,secret_hash) values(?,?,?,?)",
        id,
        user,
        version,
        digest);
  }

  public List<Map<String, Object>> rotate(byte[] digest, UUID id, byte[] presented) {
    return db.queryForList(
        """
        update login_sessions s set secret_hash=?,last_used=now()
        from users u where s.id=? and s.secret_hash=? and s.expires>clock_timestamp()
        and u.id=s.account and u.token_version=s.token_version
        returning u.id,u.role,u.token_version,extract(epoch from (s.expires-now()))::bigint as remaining
        """,
        digest,
        id,
        presented);
  }

  public int incrementVersion(int user) {
    return db.update("update users set token_version=token_version+1 where id=?", user);
  }

  public int revokeAll(int user) {
    return db.update("delete from login_sessions where account=?", user);
  }

  public int revoke(UUID id, int user) {
    return db.update("delete from login_sessions where id=? and account=?", id, user);
  }
}
