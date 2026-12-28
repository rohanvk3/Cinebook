package com.cinebook.repository;

import com.cinebook.entity.Refund;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RefundRepository {
  private final JdbcTemplate db;

  public RefundRepository(JdbcTemplate db) {
    this.db = db;
  }

  public List<Map<String, Object>> byCustomer(int user) {
    return db.queryForList(
        "select id,booking,paise,reason,state,provider_id,created from refunds where payer=? order"
            + " by created desc",
        user);
  }

  public List<Map<String, Object>> all() {
    return db.queryForList("select * from refunds order by created desc limit 100");
  }

  public int retry(UUID id) {
    return db.update(
        "update refunds set attempts=0,state='RETRY',next_at=now() where id=? and state='REVIEW'",
        id);
  }

  public int insert(
      UUID id, UUID booking, int payer, String payment, int paise, String reason, String state) {
    return db.update(
        """
        insert into refunds(id,booking,payer,payment,paise,reason,state) values(?,?,?,?,?,?,?)
        on conflict(payment) do nothing
        """,
        id,
        booking,
        payer,
        payment,
        paise,
        reason,
        state);
  }

  public List<Refund> nextRefund() {
    return db.query(
        """
        select * from refunds where state in ('QUEUED','PENDING','RETRY') and next_at<=now()
        order by next_at limit 1 for update skip locked
        """,
        (rs, index) ->
            new Refund(
                rs.getObject("id", UUID.class),
                rs.getString("payment"),
                rs.getInt("paise"),
                rs.getString("provider_id"),
                rs.getInt("attempts")));
  }

  public int updateState(String state, String provider, UUID id) {
    return db.update(
        """
        update refunds set state=?,provider_id=?,attempts=attempts+1,
        next_at=now()+least(300,15*(attempts+1))*interval '1 second' where id=?
        """,
        state,
        provider,
        id);
  }
}
