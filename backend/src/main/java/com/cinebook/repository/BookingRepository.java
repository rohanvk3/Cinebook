package com.cinebook.repository;

import com.cinebook.entity.BookingStatus;
import com.cinebook.entity.Reservation;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BookingRepository {
  private final JdbcTemplate db;

  public BookingRepository(JdbcTemplate db) {
    this.db = db;
  }

  static final String TICKETS =
      """
      select r.id,r.showing,r.expires,r.confirmed,r.cancelled,r.admitted,r.labels as seats,r.subtotal,r.fee,r.combo,r.discount,r.total+r.food_extra as total,r.food_extra,r.snacks,r.payment_ref,r.delivery,r.mail_attempts,r.mail_attempt_at,
      f.state refund_state,f.provider_id refund_id,(r.payment_failed or coalesce(po.state='FAILED',false)) payment_failed,

      s.theatre,s.starts,s.screen,s.layout,s.format,s.price,m.minutes,r.offer_code,t.name,t.city,t.address,m.title,m.art,m.id as movie,m.language,m.certificate,
      clock_timestamp() as server_time, s.starts>now()+interval '2 hours' and r.admitted is null and r.cancelled is null and r.confirmed is not null as can_cancel
      from reservations r left join refunds f on f.payment=coalesce(r.payment_ref,'demo_'||r.id::text)
      left join payment_orders po on po.order_id=r.gateway_order join shows s on s.id=r.showing join theatres t on t.id=s.theatre join movies m on m.id=s.movie
      """;

  public List<Map<String, Object>> occupiedSeats(int show) {
    return db.queryForList(
        """
        select label,case when confirmed is null then 'held' else 'booked' end as status
        from seats s join reservations r on r.id=s.reservation where s.showing=? and (confirmed is not null or expires>now()) order by label
        """,
        show);
  }

  public List<String> findLayout(int show) {
    return db.queryForList(
        "select layout from shows s join movies m on m.id=s.movie where s.id=? and not m.archived",
        String.class,
        show);
  }

  public List<Integer> lockShowPrice(int show) {
    return db.queryForList("select price from shows where id=? for update", Integer.class, show);
  }

  public Boolean hasNotStarted(int show) {
    return db.queryForObject(
        "select starts>clock_timestamp() from shows where id=?", Boolean.class, show);
  }

  public String saleLayout(int show) {
    return db.queryForObject(
        "select case when m.archived then null else s.layout end from shows s join movies m on"
            + " m.id=s.movie where s.id=?",
        String.class,
        show);
  }

  public int deleteExpiredHolds(int show) {
    return db.update(
        "delete from reservations where showing=? and confirmed is null and"
            + " expires<=clock_timestamp()",
        show);
  }

  public int createHold(Reservation hold) {
    return db.update(
        """
        insert into reservations(id,customer,showing,expires,labels,subtotal,fee)
        select ?,?,id,least(starts,clock_timestamp()+interval '5 minutes'),?,?,? from shows where id=?
        """,
        hold.id(),
        hold.customer(),
        hold.labels(),
        hold.subtotal(),
        hold.fee(),
        hold.showing());
  }

  public int claimSeat(int show, String label, UUID reservation) {
    return db.update(
        "insert into seats(showing,label,reservation) values(?,?,?) on conflict do nothing",
        show,
        label,
        reservation);
  }

  public List<Map<String, Object>> findTicket(UUID id, int user) {
    return db.queryForList(TICKETS + " where r.id=? and r.customer=?", id, user);
  }

  public List<Map<String, Object>> foodLines(UUID id) {
    return db.queryForList("select 1 from food_lines where booking=?", id);
  }

  public String customerEmail(int user) {
    return db.queryForObject("select email from users where id=?", String.class, user);
  }

  public List<Map<String, Object>> history(int user) {
    return db.queryForList(
        TICKETS
            + " where r.customer=? and (r.confirmed is not null or r.expires>now()) order by"
            + " r.expires desc,r.id desc limit 100",
        user);
  }

  public List<Map<String, Object>> page(
      int user, String search, int limit, int offset, BookingStatus status) {
    String filter =
        switch (status) {
          case ALL -> "";
          case ON_HOLD -> " and r.confirmed is null";
          case CANCELLED -> " and r.cancelled is not null";
          case CHECKED_IN -> " and r.admitted is not null";
          case CONFIRMED ->
              " and r.confirmed is not null and r.cancelled is null and r.admitted is null and"
                  + " s.starts>=now()";
          case PAST ->
              " and r.confirmed is not null and r.cancelled is null and r.admitted is null and"
                  + " s.starts<now()";
        };
    return db.queryForList(
        TICKETS
            + """
            where r.customer=? and (r.confirmed is not null or r.expires>now())
            and strpos(lower(concat_ws(' ',t.name,m.title,t.city,r.id::text)),lower(?))>0
            """
            + filter
            + " order by r.expires desc,r.id desc limit ? offset ?",
        user,
        search,
        limit,
        offset);
  }

  public List<Integer> ownedShow(UUID id, int user) {
    return db.queryForList(
        "select showing from reservations where id=? and customer=?", Integer.class, id, user);
  }

  public Integer theatre(UUID id) {
    return db.queryForObject(
        "select theatre from shows where id=(select showing from reservations where id=?)",
        Integer.class,
        id);
  }

  public int updateExtras(
      int combo, int discount, String code, String snacks, int foodExtra, UUID id) {
    return db.update(
        "update reservations set"
            + " combo=?,discount=?,offer_code=?,snacks=?,food_extra=?,gateway_order=null where id=?"
            + " and confirmed is null and expires>clock_timestamp()",
        combo,
        discount,
        code,
        snacks,
        foodExtra,
        id);
  }

  public Boolean hasGatewayOrder(UUID id) {
    return db.queryForObject(
        "select gateway_order is not null from reservations where id=?", Boolean.class, id);
  }

  public int confirm(String payment, UUID id, int user) {
    return db.update(
        """
        update reservations set confirmed=clock_timestamp(),payment_ref=?,payment_failed=false
        where id=? and customer=? and confirmed is null and expires>clock_timestamp()
        """,
        payment,
        id,
        user);
  }

  public int capturePayment(UUID id) {
    return db.update(
        "update payment_orders set state='CAPTURED' where order_id=(select gateway_order from"
            + " reservations where id=?)",
        id);
  }

  public int queueTicket(UUID id) {
    return db.update("update reservations set delivery='Queued' where id=?", id);
  }

  public List<Map<String, Object>> lockShow(int show) {
    return db.queryForList("select id from shows where id=? for update", show);
  }

  public List<Map<String, Object>> lockOpenOrder(String order) {
    return db.queryForList(
        "select state from payment_orders where order_id=? and state in ('OPEN','FAILED','RETRY')"
            + " for update",
        order);
  }

  public List<Integer> activeCheckout(UUID id, int user, String order, int paise) {
    return db.queryForList(
        """
        select theatre from reservations r join shows s on s.id=r.showing
        where r.id=? and customer=? and gateway_order=? and (r.total+r.food_extra)*100=?
        and confirmed is null and expires>clock_timestamp() and starts>clock_timestamp()
        """,
        Integer.class,
        id,
        user,
        order,
        paise);
  }

  public int markRefund(String order) {
    return db.update("update payment_orders set state='REFUND' where order_id=?", order);
  }

  public int release(UUID id, int user) {
    return db.update(
        "delete from reservations where id=? and customer=? and confirmed is null", id, user);
  }

  public int cancel(UUID id) {
    return db.update(
        """
        update reservations r set cancelled=clock_timestamp() from shows s where r.showing=s.id and r.id=? and r.confirmed is not null and r.cancelled is null and r.admitted is null and s.starts>clock_timestamp()+interval '2 hours'
        """,
        id);
  }

  public Map<String, Object> refundDetails(UUID id) {
    return db.queryForMap(
        "select payment_ref,(total+food_extra)*100 paise from reservations where id=?", id);
  }

  public int releaseSeats(UUID id) {
    return db.update("delete from seats where reservation=?", id);
  }

  public String gatewayOrder(UUID id) {
    return db.queryForObject("select gateway_order from reservations where id=?", String.class, id);
  }
}
