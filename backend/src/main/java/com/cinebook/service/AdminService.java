package com.cinebook.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.cinebook.dto.MovieRequest;
import com.cinebook.dto.ShowBatchRequest;
import com.cinebook.dto.ShowRequest;
import com.cinebook.dto.TheatreRequest;
import com.cinebook.entity.MenuItem;
import com.cinebook.entity.Movie;
import com.cinebook.entity.Screening;
import com.cinebook.entity.Theatre;
import com.cinebook.repository.AdminRepository;
import com.cinebook.security.VenueAccess;
import com.cinebook.util.ShowRates;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminService {

  private final VenueAccess access;

  private final AdminRepository repository;

  AdminService(VenueAccess access, AdminRepository repository) {
    this.access = access;
    this.repository = repository;
  }

  private ResponseStatusException missing() {
    return new ResponseStatusException(NOT_FOUND, "Record not found");
  }

  public Map<?, ?> theatre(TheatreRequest t) {
    return repository.insertTheatre(new Theatre(t.name().strip(), t.city().strip(), t.address()));
  }

  public void editTheatre(int id, TheatreRequest t) {
    if (repository.updateTheatre(new Theatre(t.name().strip(), t.city().strip(), t.address()), id)
        == 0) throw missing();
  }

  public void removeTheatre(int id) {
    if (repository.deleteEmptyTheatre(id) == 0)
      throw new ResponseStatusException(CONFLICT, "Only cinemas without screenings can be removed");
  }

  public Map<?, ?> movie(MovieRequest m) {
    return writeMovie(null, m);
  }

  @Transactional
  public Map<?, ?> editMovie(int id, MovieRequest m) {
    return writeMovie(id, m);
  }

  private Map<?, ?> writeMovie(Integer id, MovieRequest m) {
    if (m.poster() != null
        && !m.poster().matches("https://image[.]tmdb[.]org/t/p/w500/[a-zA-Z0-9_-]+[.](jpg|png)")
        && !(id != null && Boolean.TRUE.equals(repository.hasSamplePoster(id, m.poster())))
        && !m.poster().matches("data:image/(jpeg|png|webp);base64,[A-Za-z0-9+/=]+"))
      throw new ResponseStatusException(BAD_REQUEST, "Upload a JPEG, PNG or WebP poster");
    var movie =
        new Movie(
            m.title().strip(),
            m.genre(),
            m.language(),
            m.minutes(),
            m.story(),
            m.art(),
            m.certificate(),
            Objects.toString(m.director(), ""),
            Objects.toString(m.actors(), ""),
            m.poster(),
            m.trailer());
    if (id == null) return repository.insertMovie(movie);
    var row = repository.lockRuntime(id);
    if (row.isEmpty()) throw missing();
    if (m.minutes() != row.get(0) && !repository.upcomingShows(id).isEmpty())
      throw new ResponseStatusException(CONFLICT, "Runtime is fixed while shows are scheduled");
    return repository.updateMovie(movie, id);
  }

  public void removeMovie(int id) {
    if (repository.deleteUnscheduledMovie(id) == 0)
      throw new ResponseStatusException(CONFLICT, "Only unscheduled movies can be removed");
  }

  @Transactional
  public List<Map<?, ?>> batch(ShowBatchRequest input) {
    access.restrict(input.theatre());
    List<Map<?, ?>> result = new ArrayList<>();
    for (Instant start : input.starts().stream().sorted().toList()) {
      int price = ShowRates.price(start, input.price(), input.weekend(), input.evening());
      result.add(
          show(
              new ShowRequest(
                  input.movie(), input.theatre(), input.screen(), start, price, input.format())));
    }
    return result;
  }

  @Transactional
  public Map<?, ?> show(ShowRequest s) {
    access.restrict(s.theatre());
    if (repository.lockTheatre(s.theatre()).isEmpty() || repository.lockMovie(s.movie()).isEmpty())
      throw missing();
    var start = Timestamp.from(s.starts());
    if (!repository.overlappingShows(s.movie(), s.theatre(), s.screen(), start).isEmpty())
      throw new ResponseStatusException(
          CONFLICT, "This screen already has a film playing at that time");
    return repository.insertShow(
        new Screening(
            s.movie(),
            s.theatre(),
            s.screen(),
            start,
            s.price(),
            Objects.requireNonNullElse(s.format(), "2D")));
  }

  @Transactional
  public void remove(int id) {
    Integer venue = access.restrict(null);
    if (repository.lockFutureShow(id, venue).isEmpty()) throw missing();
    repository.deleteExpiredHolds(id);
    if (repository.deleteUnbookedShow(id) == 0)
      throw new ResponseStatusException(
          CONFLICT, "A show with holds or ticket history cannot be removed");
  }

  public Map<?, ?> overview() {
    return Map.of(
        "stats",
        repository.bookingStats(),
        "cities",
        repository.revenueByCity(),
        "recent",
        repository.recentTickets());
  }

  public Map<?, ?> inspect(UUID id) {
    Integer venue = access.restrict(null);
    var ticket = repository.findTicket(id, venue).stream().findFirst().orElseThrow(this::missing);
    if (venue != null)
      ticket
          .keySet()
          .removeAll(
              List.of("payment_ref", "refund_id", "mail_attempt_at", "mail_attempts", "delivery"));
    ticket.put("items", MenuItem.cart(ticket));
    ticket.put("menu", MenuItem.items);
    return ticket;
  }

  @Transactional
  public Map<?, ?> admit(UUID id) {
    Integer venue = access.restrict(null);
    if (repository.admit(id, venue) == 0)
      throw new ResponseStatusException(
          CONFLICT, "Ticket unavailable, already used or outside the admission window");
    return inspect(id);
  }
}
