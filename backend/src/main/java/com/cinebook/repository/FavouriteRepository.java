package com.cinebook.repository;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class FavouriteRepository {
  private final JdbcTemplate db;

  public FavouriteRepository(JdbcTemplate db) {
    this.db = db;
  }

  public List<Integer> theatres(int user) {
    return db.queryForList(
        "select theatre from favourites where customer=? order by theatre", Integer.class, user);
  }

  public int save(int user, int theatre) {
    return db.update(
        "insert into favourites(customer,theatre) select ?,id from theatres where id=? on conflict"
            + " do nothing",
        user,
        theatre);
  }

  public int remove(int user, int theatre) {
    return db.update("delete from favourites where customer=? and theatre=?", user, theatre);
  }
}
