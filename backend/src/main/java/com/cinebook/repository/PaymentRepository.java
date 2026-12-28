package com.cinebook.repository;

import com.cinebook.entity.PaymentOrder;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentRepository {
  private final JdbcTemplate db;

  public PaymentRepository(JdbcTemplate db) {
    this.db = db;
  }

  public List<PaymentOrder> nextOrder() {
    return db.query(
        """
         select * from payment_orders where state in ('OPEN','FAILED','RETRY') and next_at<=now()
         order by next_at limit 1
        """,
        (rs, index) ->
            new PaymentOrder(
                rs.getString("order_id"),
                rs.getObject("booking", UUID.class),
                rs.getInt("payer"),
                rs.getInt("showing"),
                rs.getInt("paise")));
  }

  public int reschedule(String state, String order) {
    return db.update(
        """
        update payment_orders set state=case when created<now()-interval '1 hour' then 'REVIEW' else ? end,
        next_at=now()+case when created>now()-interval '6 minutes' then interval '30 seconds' else interval '5 minutes' end
        where order_id=? and state in ('OPEN','FAILED','RETRY')
        """,
        state,
        order);
  }

  public Long eventCount() {
    return db.queryForObject("select count(*) from gateway_events", Long.class);
  }

  public int saveEvent(String id, String kind) {
    return db.update(
        "insert into gateway_events(event_id,kind) values(?,?) on conflict do nothing", id, kind);
  }

  public List<PaymentOrder> findOrder(String order) {
    return db.query(
        "select * from payment_orders where order_id=?",
        (rs, index) ->
            new PaymentOrder(
                rs.getString("order_id"),
                rs.getObject("booking", UUID.class),
                rs.getInt("payer"),
                rs.getInt("showing"),
                rs.getInt("paise")),
        order);
  }

  public int markFailed(String order) {
    return db.update(
        "update payment_orders set state='FAILED' where order_id=? and state in ('OPEN','RETRY')",
        order);
  }

  public List<UUID> applyRefund(
      String state, String provider, String payment, long paise, String receipt) {
    return db.queryForList(
        """
        update refunds set state=?,provider_id=? where payment=? and paise=? and (provider_id=? or (provider_id is null and id::text=?))
        and state in ('QUEUED','PENDING','RETRY','REVIEW') returning id
        """,
        UUID.class,
        state,
        provider,
        payment,
        paise,
        provider,
        receipt);
  }

  public List<Map<String, Object>> activeHold(UUID id) {
    return db.queryForList(
        "select gateway_order,total+food_extra amount from reservations where id=? and confirmed is"
            + " null and expires>clock_timestamp()",
        id);
  }

  public int linkOrder(String order, UUID id) {
    return db.update("update reservations set gateway_order=? where id=?", order, id);
  }

  public int saveOrder(String order, int paise, UUID id) {
    return db.update(
        "insert into payment_orders(order_id,booking,payer,showing,paise) select"
            + " ?,id,customer,showing,? from reservations where id=? on conflict do nothing",
        order,
        paise,
        id);
  }

  public List<Map<String, Object>> recentOrders() {
    return db.queryForList("select * from payment_orders order by created desc limit 100");
  }

  public int markPaymentFailed(UUID id) {
    return db.update(
        "update reservations set payment_failed=true where id=? and confirmed is null and"
            + " expires>clock_timestamp()",
        id);
  }
}
