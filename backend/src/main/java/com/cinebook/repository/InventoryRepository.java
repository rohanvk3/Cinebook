package com.cinebook.repository;

import com.cinebook.entity.Stock;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InventoryRepository {
  private final JdbcTemplate db;

  public InventoryRepository(JdbcTemplate db) {
    this.db = db;
  }

  public int ensureStock(int theatre) {
    return db.update(
        """
        insert into stock(theatre,item,price) select ?,x.id,x.price from
        (values ('combo',220),('popcorn',140),('nachos',165),('pizza',245),('burger',175),('fries',105),('cola',90),('lime',110),('brownie',155)) x(id,price)
        on conflict do nothing
        """,
        theatre);
  }

  public List<Map<String, Object>> lockStock(int theatre) {
    return db.queryForList(
        "select item from stock where theatre=? order by item for update", theatre);
  }

  public List<Stock> stock(int theatre, UUID booking) {
    return db.query(
        """
        select s.*,coalesce(a.held,0) held,coalesce(a.sold,0) sold,own.quantity own,own.price oldprice
        from stock s left join (
        select item,sum(quantity) filter(where confirmed is null) held,sum(quantity) filter(where confirmed is not null) sold
        from food_lines f join reservations r on r.id=f.booking
        where f.theatre=? and r.cancelled is null and (r.confirmed is not null or r.expires>clock_timestamp()) group by item
        ) a on s.item=a.item left join food_lines own on own.item=s.item and own.booking=? where s.theatre=?
        """,
        (rs, index) ->
            new Stock(
                rs.getString("item"),
                rs.getInt("units"),
                rs.getInt("price"),
                rs.getBoolean("active"),
                rs.getInt("held"),
                rs.getInt("sold"),
                rs.getObject("own", Integer.class),
                rs.getObject("oldprice", Integer.class)),
        theatre,
        booking,
        theatre);
  }

  public int updateItem(int units, int price, boolean active, int theatre, String item) {
    return db.update(
        "update stock set units=?,price=?,active=? where theatre=? and item=?",
        units,
        price,
        active,
        theatre,
        item);
  }

  public int clearItems(UUID booking) {
    return db.update("delete from food_lines where booking=?", booking);
  }

  public int addItem(UUID booking, String item, int theatre, int quantity, int price) {
    return db.update(
        "insert into food_lines values(?,?,?,?,?)", booking, item, theatre, quantity, price);
  }
}
