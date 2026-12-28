package com.cinebook.repository;

import com.cinebook.entity.VerifiedSession;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ManagedLoginRepository {
  private final JdbcTemplate db;

  public ManagedLoginRepository(JdbcTemplate db) {
    this.db = db;
  }

  public List<VerifiedSession> verifiedSession(UUID subject, UUID session) {
    return db.query(
        """
        select lower(u.email) as email, left(coalesce(nullif(trim(u.name),''),'Viewer'),60) as name,
          s."expiresAt" as expires
        from neon_auth."user" u join neon_auth.session s on u.id=s."userId"
        where u.id=? and u."emailVerified" and u.banned is not true
          and s.id=? and s."expiresAt">clock_timestamp() and s."impersonatedBy" is null
        """,
        (rs, index) ->
            new VerifiedSession(
                rs.getString("email"), rs.getString("name"), rs.getTimestamp("expires")),
        subject,
        session);
  }

  public int claimSession(UUID session, Timestamp expires) {
    return db.update(
        "insert into managed_sign_ins(provider_session,expires) values(?,?) on conflict do nothing",
        session,
        expires);
  }

  public int register(String email, String name, UUID subject) {
    return db.update(
        "insert into users(email,name,verified_at,neon_subject) values(?,?,now(),?) on conflict do"
            + " nothing",
        email,
        name,
        subject);
  }

  public List<Map<String, Object>> findAccount(UUID subject, String email) {
    return db.queryForList(
        "select id,role,token_version from users where neon_subject=? and email=? and verified_at"
            + " is not null",
        subject,
        email);
  }
}
