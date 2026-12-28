package com.cinebook.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class EmailCodeRepository {
  private final JdbcTemplate db;

  public EmailCodeRepository(JdbcTemplate db) {
    this.db = db;
  }

  public int countRequest(String address, int limit) {
    return db.update(
        """
        insert into code_limits(source) values(?)
        on conflict(source) do update set
          requests=case when code_limits.since<=now()-interval '1 hour' then 1 else code_limits.requests+1 end,
          since=case when code_limits.since<=now()-interval '1 hour' then now() else code_limits.since end
        where code_limits.since<=now()-interval '1 hour' or code_limits.requests<?
        """,
        address,
        limit);
  }

  public int saveSignupCode(String email, String digest) {
    return db.update(
        """
        insert into signup_codes(email,digest) select ?,? where not exists(select 1 from users where email=?)
        on conflict(email) do update set digest=excluded.digest,issued=clock_timestamp(),tries=0
        where signup_codes.issued < now()-interval '60 seconds'
        """,
        email,
        digest,
        email);
  }

  public int saveAccountCode(String purpose, String digest, String email, boolean login) {
    return db.update(
        """
        insert into email_codes(account,purpose,digest)
        select id,?,? from users where email=? and (password is not null or
          (? and role='CUSTOMER' and verified_at is not null and google_id is null and neon_subject is null)) for update
        on conflict(account,purpose) do update set digest=excluded.digest,issued=now(),tries=0
        where email_codes.issued < now()-interval '60 seconds'
        """,
        purpose,
        digest,
        email,
        login);
  }

  public List<Map<String, Object>> findAccount(String email, boolean login) {
    return db.queryForList(
        """
        select id,role,token_version from users where email=? and (password is not null or
          (? and role='CUSTOMER' and verified_at is not null and google_id is null and neon_subject is null)) for update
        """,
        email,
        login);
  }

  public List<String> attemptCode(int user, String purpose) {
    return db.queryForList(
        "update email_codes set tries=tries+1 where account=? and purpose=? and tries<5 and issued"
            + " > clock_timestamp()-interval '10 minutes' returning digest",
        String.class,
        user,
        purpose);
  }

  public int verifyEmail(int user) {
    return db.update("update users set verified_at=coalesce(verified_at,now()) where id=?", user);
  }

  public int resetPassword(String password, int user) {
    return db.update(
        "update users set password=?,token_version=token_version+1 where id=?", password, user);
  }

  public int clearCodes(int user) {
    return db.update("delete from email_codes where account=?", user);
  }

  public int revokeSessions(int user) {
    return db.update("delete from login_sessions where account=?", user);
  }

  public int consumeLoginCode(int user) {
    return db.update("delete from email_codes where account=? and purpose='LOGIN'", user);
  }
}
