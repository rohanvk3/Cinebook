package com.cinebook.repository;

import com.cinebook.entity.TicketJob;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TicketRepository {
  private final JdbcTemplate db;

  public TicketRepository(JdbcTemplate db) {
    this.db = db;
  }

  public int queueNotice(UUID refund, String kind) {
    return db.update(
        "insert into mail_jobs(refund,kind) values(?,?) on conflict do nothing", refund, kind);
  }

  public List<Map<String, Object>> nextNotice() {
    return db.queryForList(
        """
        select j.id,j.kind,f.booking,f.paise,f.provider_id,u.email,m.title
        from mail_jobs j join refunds f on j.refund=f.id join users u on u.id=f.payer
        left join reservations r on r.id=f.booking left join shows s on s.id=r.showing left join movies m on m.id=s.movie
        where j.next_at<=now() and j.sent is null and j.attempts<4
        order by j.id limit 1 for update of j skip locked
        """);
  }

  public int retryNotice(long id) {
    return db.update(
        "update mail_jobs set attempts=attempts+1,next_at=now()+interval '1 minute'*(attempts+1)"
            + " where id=?",
        id);
  }

  public int markSent(long id) {
    return db.update("update mail_jobs set sent=now(),attempts=attempts+1 where id=?", id);
  }

  public String customerEmail(int user) {
    return db.queryForObject("select email from users where id=?", String.class, user);
  }

  public List<TicketJob> nextTicket() {
    return db.query(
        """
        select id,customer from reservations where delivery='Queued' and cancelled is null
          and confirmed is not null order by confirmed limit 1 for update skip locked
        """,
        (rs, index) -> new TicketJob(rs.getObject("id", UUID.class), rs.getInt("customer")));
  }

  public int markDelivery(String state, UUID id) {
    return db.update(
        "update reservations set"
            + " delivery=?,mail_attempt_at=clock_timestamp(),mail_attempts=mail_attempts+1 where"
            + " id=?",
        state,
        id);
  }

  public int resend(UUID id, int user) {
    return db.update(
        """
        update reservations set delivery='Queued' where id=? and customer=? and confirmed is not null and cancelled is null
        and delivery is distinct from 'Queued' and mail_attempts<4
        and (mail_attempt_at is null or mail_attempt_at<clock_timestamp()-interval '60 seconds')
        """,
        id,
        user);
  }
}
