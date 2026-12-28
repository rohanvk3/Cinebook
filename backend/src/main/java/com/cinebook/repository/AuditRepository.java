package com.cinebook.repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AuditRepository {
  private final JdbcTemplate db;

  public AuditRepository(JdbcTemplate db) {
    this.db = db;
  }

  public List<Map<String, Object>> events(long before, boolean failures) {
    return db.queryForList(
        """
        select id,occurred,request_id,actor,event,method,route,status from audit_events
        where id < ? and (? = false or status >= 400) order by id desc limit 21
        """,
        before,
        failures);
  }

  public Map<String, Object> requestWindow(String address, String bucket) {
    return db.queryForMap(
        """
        insert into api_windows(client_key,bucket,window_start,hits)
        values(?,?,date_trunc('minute',now()),1)
        on conflict(client_key,bucket) do update set
        window_start=excluded.window_start,
        hits=case when api_windows.window_start=excluded.window_start then api_windows.hits+1 else 1 end
        returning hits, 60-floor(extract(second from now()))::int as retry
        """,
        address,
        bucket);
  }

  public int record(UUID id, Object actor, String event, String method, String route, int status) {
    return db.update(
        "insert into audit_events(request_id,actor,event,method,route,status)"
            + " values(?,?,?,left(?,12),left(?,250),?)",
        id,
        actor,
        event,
        method,
        route,
        status);
  }

  public int expireSignIns() {
    return db.update("delete from managed_sign_ins where expires < now()");
  }

  public int expireCodeLimits() {
    return db.update("delete from code_limits where since < now()-interval '1 hour'");
  }

  public int expireWindows() {
    return db.update("delete from api_windows where window_start < now()-interval '2 hours'");
  }

  public int expireCodes() {
    return db.update("delete from signup_codes where issued < now()-interval '10 minutes'");
  }

  public int expireSessions() {
    return db.update(
        "delete from login_sessions where expires < now() or not exists(select 1 from users u where"
            + " u.id=login_sessions.account and u.token_version=login_sessions.token_version)");
  }

  public int expireEvents() {
    return db.update("delete from audit_events where occurred < now()-interval '90 days'");
  }
}
