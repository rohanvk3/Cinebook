package com.cinebook.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CatalogRepository {
  private final JdbcTemplate db;

  public CatalogRepository(JdbcTemplate db) {
    this.db = db;
  }

  public String revision() {
    return db.queryForObject(
        "select revision::text from catalog_revision where singleton", String.class);
  }

  static final String LIST =
      """
      select s.*,t.name,t.city,t.address,m.title,m.art,m.language,m.minutes,m.certificate,
      s.capacity-occupied.total as available,
      length(s.layout)-length(replace(s.layout,'W',''))-occupied.bays as wheelchair_available
      from shows s join theatres t on t.id=s.theatre join movies m on m.id=s.movie
      cross join lateral (
        select count(*) as total, count(*) filter (where
          substr(split_part(s.layout,'/',ascii(a.label)-64),substr(a.label,2)::integer,1)='W'
        ) as bays
        from seats a join reservations r on r.id=a.reservation
        where a.showing=s.id and (r.confirmed is not null or r.expires>now())
      ) occupied
      """;

  public List<Map<String, Object>> movies() {
    return db.queryForList(
        """
        select m.*,coalesce(round((m.seed_score*m.votes+coalesce(r.points,0))/nullif(m.votes+coalesce(r.n,0),0),1),0) as rating,
        m.votes+coalesce(r.n,0) as ratings,coalesce(c.cities,'') cities
        from movies m left join (select movie,sum(score) points,count(*) n from reviews group by movie) r on r.movie=m.id
        left join (select movie,string_agg(distinct city,'|') cities from shows s join theatres t on t.id=s.theatre where starts>now() group by movie) c on c.movie=m.id where not m.archived order by m.sample_screen nulls last,m.id
        """);
  }

  public List<Map<String, Object>> theatres() {
    return db.queryForList("select * from theatres order by id");
  }

  public List<Map<String, Object>> shows(Integer movie, Integer theatre, String city) {
    return db.queryForList(
        LIST
            + " where not m.archived and starts>now() and movie=coalesce(?,movie) and"
            + " theatre=coalesce(?,theatre) and city=coalesce(?,city) order by starts,s.id",
        movie,
        theatre,
        city);
  }

  public List<Map<String, Object>> show(int id) {
    return db.queryForList(LIST + " where s.id=? and not m.archived and starts>now()", id);
  }

  public List<Integer> savedMovies(int user) {
    return db.queryForList(
        "select movie from saved s join movies m on m.id=s.movie where customer=? and not"
            + " m.archived",
        Integer.class,
        user);
  }

  public int saveMovie(int user, int movie) {
    return db.update("insert into saved values(?,?) on conflict do nothing", user, movie);
  }

  public int removeMovie(int user, int movie) {
    return db.update("delete from saved where customer=? and movie=?", user, movie);
  }

  public List<Map<String, Object>> reviews(int movie) {
    return db.queryForList(
        "select u.name,r.score,r.body,r.posted from reviews r join users u on u.id=r.customer where"
            + " movie=? order by posted desc limit 50",
        movie);
  }

  public int saveReview(int user, int movie, int score, String body) {
    return db.update(
        "insert into reviews(customer,movie,score,body) values(?,?,?,?) on conflict(customer,movie)"
            + " do update set score=excluded.score,body=excluded.body,posted=now()",
        user,
        movie,
        score,
        body);
  }
}
