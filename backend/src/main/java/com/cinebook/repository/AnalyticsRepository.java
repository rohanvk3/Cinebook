package com.cinebook.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AnalyticsRepository {
  private final JdbcTemplate db;

  public AnalyticsRepository(JdbcTemplate db) {
    this.db = db;
  }

  public List<Map<String, Object>> dailyReport(int days, Integer theatre) {
    return db.queryForList(
        """
        with calendar as (
        select (now() at time zone 'Asia/Kolkata')::date - n as day from generate_series(0,? - 1) n
        ), sales as (
        select (r.confirmed at time zone 'Asia/Kolkata')::date as day, r.cancelled,
        r.total+r.food_extra gross, r.combo*220+r.food_extra food,
        array_length(string_to_array(r.labels,','),1) seats, m.title
        from reservations r join shows s on s.id=r.showing join movies m on s.movie=m.id
        where r.confirmed >= ((select min(day) from calendar)::timestamp at time zone 'Asia/Kolkata')
        and r.confirmed<=now() and s.theatre=coalesce(?,s.theatre))
        select c.day::text as day, s.title,
        count(title) filter(where cancelled is null) bookings, count(cancelled) cancelled,
        coalesce(sum(gross) filter(where cancelled is null),0) sales,
        coalesce(sum(seats) filter(where cancelled is null),0) tickets,
        coalesce(sum(food) filter(where cancelled is null),0) food
        from calendar c left join sales s using(day) group by c.day,s.title order by c.day,s.title
        """,
        days,
        theatre);
  }
}
