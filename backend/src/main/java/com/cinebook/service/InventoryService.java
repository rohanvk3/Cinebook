package com.cinebook.service;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.cinebook.dto.InventoryChange;
import com.cinebook.dto.InventoryItem;
import com.cinebook.entity.MenuItem;
import com.cinebook.repository.InventoryRepository;
import com.cinebook.security.VenueAccess;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {

  private final InventoryRepository repository;

  private final VenueAccess access;

  InventoryService(VenueAccess access, InventoryRepository repository) {
    this.access = access;
    this.repository = repository;
  }

  // Use the same ordering for checkout and management to avoid lock inversions.
  public void prepare(int theatre, boolean lock) {
    repository.ensureStock(theatre);
    if (lock) repository.lockStock(theatre);
  }

  public List<InventoryItem> list(int theatre, UUID booking) {
    var rows = repository.stock(theatre, booking);
    return MenuItem.items.stream()
        .map(
            m -> {
              var r = rows.stream().filter(x -> m.id().equals(x.item())).findFirst().orElseThrow();
              int units = r.units(), held = r.held(), sold = r.sold();
              int own = Objects.requireNonNullElse(r.own(), 0);
              boolean active = r.active();
              int price = Objects.requireNonNullElse(r.oldPrice(), r.price());
              return new InventoryItem(
                  m.id(),
                  m.name(),
                  m.category(),
                  price,
                  own + (active ? units - held - sold : 0),
                  held,
                  sold,
                  units,
                  active);
            })
        .toList();
  }

  public List<InventoryItem> view(int venue) {
    access.restrict(venue);
    prepare(venue, false);
    return list(venue, null);
  }

  @Transactional
  public InventoryItem edit(int venue, String id, InventoryChange body) {
    access.restrict(venue);
    prepare(venue, true);
    var item =
        list(venue, null).stream()
            .filter(m -> m.id().equals(id))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "No such item"));
    if (body.price() < 1
        || body.price() > 5000
        || body.units() > 1000000
        || body.units() < item.held() + item.sold())
      throw new ResponseStatusException(
          CONFLICT,
          "Check the price and allocated stock. Stock must cover all held and sold units.");
    repository.updateItem(body.units(), body.price(), body.active(), venue, id);
    return list(venue, null).stream().filter(m -> m.id().equals(id)).findFirst().orElseThrow();
  }

  public int reserve(int venue, UUID booking, Map<String, Integer> cart) {
    prepare(venue, true);
    var menu = list(venue, booking);
    repository.clearItems(booking);
    int amount = 0;
    for (InventoryItem m : menu) {
      int n = cart.getOrDefault(m.id(), 0);
      if (n == 0) continue;
      if (n > m.available())
        throw new ResponseStatusException(
            CONFLICT, m.name() + " is no longer available in that quantity. Refresh and retry.");
      repository.addItem(booking, m.id(), venue, n, m.price());
      amount += n * m.price();
    }
    return amount;
  }
}
