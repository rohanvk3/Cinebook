package com.cinebook.repository;

import com.cinebook.entity.Movie;
import com.cinebook.entity.Screening;
import com.cinebook.entity.Theatre;
import com.cinebook.util.SeatLayout;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminRepository {
  private final JdbcTemplate db;

  public AdminRepository(JdbcTemplate db) {
    this.db = db;
  }

  public Map<String, Object> insertTheatre(Theatre theatre) {
    return db.queryForMap(
        "insert into theatres(name,city,address) values(?,?,?) returning *",
        theatre.name(),
        theatre.city(),
        theatre.address());
  }

  public int updateTheatre(Theatre theatre, int id) {
    return db.update(
        "update theatres set name=?,city=?,address=? where id=?",
        theatre.name(),
        theatre.city(),
        theatre.address(),
        id);
  }

  public int deleteEmptyTheatre(int id) {
    return db.update(
        "delete from theatres where id=? and not exists(select from shows where theatre=?)",
        id,
        id);
  }

  public Boolean hasSamplePoster(int id, String poster) {
    return db.queryForObject(
        "select exists(select 1 from movies where id=? and sample_screen is not null and poster=?)",
        Boolean.class,
        id,
        poster);
  }

  public Map<String, Object> insertMovie(Movie movie) {
    return db.queryForMap(
        "insert into"
            + " movies(title,genre,language,minutes,story,art,certificate,director,actors,poster,trailer)"
            + " values(?,?,?,?,?,?,?,?,?,?,?) returning *",
        movie.title(),
        movie.genre(),
        movie.language(),
        movie.minutes(),
        movie.story(),
        movie.art(),
        movie.certificate(),
        movie.director(),
        movie.actors(),
        movie.poster(),
        movie.trailer());
  }

  public List<Integer> lockRuntime(int id) {
    return db.queryForList("select minutes from movies where id=? for update", Integer.class, id);
  }

  public List<Map<String, Object>> upcomingShows(int movie) {
    return db.queryForList("select 1 from shows where movie=? and starts>now() limit 1", movie);
  }

  public Map<String, Object> updateMovie(Movie movie, int id) {
    return db.queryForMap(
        "update movies set"
            + " title=?,genre=?,language=?,minutes=?,story=?,art=?,certificate=?,director=?,actors=?,poster=?,trailer=?"
            + " where id=? returning *",
        movie.title(),
        movie.genre(),
        movie.language(),
        movie.minutes(),
        movie.story(),
        movie.art(),
        movie.certificate(),
        movie.director(),
        movie.actors(),
        movie.poster(),
        movie.trailer(),
        id);
  }

  public int deleteUnscheduledMovie(int movie) {
    return db.update(
        "delete from movies where id=? and not exists(select from shows where movie=?)",
        movie,
        movie);
  }

  public List<Map<String, Object>> lockTheatre(int theatre) {
    return db.queryForList("select id from theatres where id=? for update", theatre);
  }

  public List<Map<String, Object>> lockMovie(int movie) {
    return db.queryForList("select id from movies where id=? and not archived for share", movie);
  }

  public List<Map<String, Object>> overlappingShows(
      int movie, int theatre, int screen, Timestamp start) {
    return db.queryForList(
        """
        select s.id from shows s join movies m on m.id=s.movie join movies n on n.id=?
        where s.theatre=? and s.screen=? and s.starts < cast(? as timestamptz) + n.minutes*interval '1 minute'
        and s.starts + m.minutes*interval '1 minute' > ?
        """,
        movie,
        theatre,
        screen,
        start,
        start);
  }

  public Map<String, Object> insertShow(Screening show) {
    return db.queryForMap(
        "insert into shows(movie,theatre,screen,starts,price,format,layout,capacity) select"
            + " ?,?,?,?,?,?,coalesce(l.layout,'"
            + SeatLayout.DEFAULT
            + "'),coalesce(l.capacity,80) from (select 1) a left join screen_maps l on l.theatre=?"
            + " and l.screen=? returning *",
        show.movie(),
        show.theatre(),
        show.screen(),
        show.starts(),
        show.price(),
        show.format(),
        show.theatre(),
        show.screen());
  }

  public List<Map<String, Object>> lockFutureShow(int id, Integer venue) {
    return db.queryForList(
        "select id from shows where id=? and theatre=coalesce(?,theatre) and starts>now() for"
            + " update",
        id,
        venue);
  }

  public int deleteExpiredHolds(int show) {
    return db.update(
        "delete from reservations where showing=? and confirmed is null and"
            + " expires<=clock_timestamp()",
        show);
  }

  public int deleteUnbookedShow(int show) {
    return db.update(
        "delete from shows where id=? and not exists(select 1 from reservations where showing=?)",
        show,
        show);
  }

  public Map<String, Object> bookingStats() {
    return db.queryForMap(
        """
        select count(*) filter(where cancelled is null) bookings, count(cancelled) cancellations,
        coalesce(sum(total+food_extra) filter(where cancelled is null),0) revenue, count(admitted) admissions
        from reservations where confirmed is not null
        """);
  }

  public List<Map<String, Object>> revenueByCity() {
    return db.queryForList(
        """
        select t.city,count(*) bookings,sum(total+food_extra) revenue from reservations r join shows s on s.id=r.showing join theatres t on t.id=s.theatre
        where confirmed is not null and cancelled is null group by t.city order by revenue desc
        """);
  }

  public List<Map<String, Object>> recentTickets() {
    return db.queryForList(
        BookingRepository.TICKETS
            + " where r.confirmed is not null order by r.confirmed desc limit 30");
  }

  public List<Map<String, Object>> findTicket(UUID id, Integer venue) {
    return db.queryForList(
        BookingRepository.TICKETS
            + " where r.id=? and r.confirmed is not null and s.theatre=coalesce(?,s.theatre)",
        id,
        venue);
  }

  public int admit(UUID id, Integer venue) {
    return db.update(
        """
        update reservations r set admitted=clock_timestamp() from shows s join movies m on s.movie=m.id
        where r.id=? and s.theatre=coalesce(?,s.theatre) and r.showing=s.id and r.confirmed is not null and r.admitted is null and r.cancelled is null
        and clock_timestamp() between s.starts - interval '45 minutes' and s.starts + m.minutes*interval '1 minute'
        """,
        id,
        venue);
  }
}
