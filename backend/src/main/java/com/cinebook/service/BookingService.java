package com.cinebook.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.cinebook.config.MailSettings;
import com.cinebook.dto.BookingExtras;
import com.cinebook.dto.PaymentProof;
import com.cinebook.dto.Receipt;
import com.cinebook.dto.SeatSelection;
import com.cinebook.entity.BookingStatus;
import com.cinebook.entity.MenuItem;
import com.cinebook.entity.PaymentOrder;
import com.cinebook.entity.Reservation;
import com.cinebook.event.SeatsChanged;
import com.cinebook.integration.RazorpayClient;
import com.cinebook.repository.BookingRepository;
import com.cinebook.util.Pricing;
import com.cinebook.util.SeatLayout;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {

  private final BookingRepository repository;
  private final ApplicationEventPublisher events;

  private final InventoryService stock;
  private final RazorpayClient gateway;
  private final MailSettings mail;

  private final RefundService refunds;

  BookingService(
      RefundService refunds,
      RazorpayClient gateway,
      MailSettings mail,
      BookingRepository repository,
      ApplicationEventPublisher events,
      InventoryService stock) {
    this.refunds = refunds;
    this.gateway = gateway;
    this.mail = mail;
    this.stock = stock;
    this.repository = repository;
    this.events = events;
  }

  public List<?> seats(int show) {
    return repository.occupiedSeats(show);
  }

  @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
  public Map<?, ?> seatMap(int show) {
    var layouts = repository.findLayout(show);
    if (layouts.isEmpty()) throw new ResponseStatusException(NOT_FOUND, "Unknown show");
    return Map.of("layout", layouts.get(0), "seats", seats(show));
  }

  // Serialize changes to this auditorium at this time. Reload clock after waiting.
  public int lock(int show) {
    var prices = repository.lockShowPrice(show);
    if (prices.isEmpty()) throw new ResponseStatusException(NOT_FOUND, "Unknown show");
    if (!Boolean.TRUE.equals(repository.hasNotStarted(show)))
      throw new ResponseStatusException(CONFLICT, "Show has started");
    return prices.get(0);
  }

  static boolean valid(List<String> seats) {
    return valid(seats, SeatLayout.DEFAULT);
  }

  static boolean valid(List<String> seats, String layout) {
    return (seats != null
        && !seats.isEmpty()
        && seats.size() <= 8
        && new HashSet<>(seats).size() == seats.size()
        && seats.stream().allMatch(x -> SeatLayout.contains(layout, x)));
  }

  @Transactional
  public Map<String, Object> hold(int show, int user, SeatSelection selection) {
    int base = lock(show);
    String current = repository.saleLayout(show);
    if (current == null)
      throw new ResponseStatusException(CONFLICT, "This screening is no longer on sale.");
    if (selection.layout() != null && !selection.layout().equals(current))
      throw new ResponseStatusException(
          CONFLICT, "The seating plan changed. Please select your seats again.");
    if (!valid(selection.seats(), current))
      throw new ResponseStatusException(
          BAD_REQUEST, "Choose 1–8 distinct, enabled seats on this screen");

    repository.deleteExpiredHolds(show);

    var id = UUID.randomUUID();
    Pricing price = Pricing.calculate(base, selection.seats(), 0, "");
    repository.createHold(
        new Reservation(
            id, user, show, String.join(", ", selection.seats()), price.subtotal(), price.fee()));
    for (String seat : selection.seats()) {
      if (repository.claimSeat(show, seat, id) == 0)
        throw new ResponseStatusException(
            CONFLICT, "Seat " + seat + " was just taken. Choose another seat.");
    }
    events.publishEvent(new SeatsChanged(show));
    return ticket(id, user);
  }

  public Map<String, Object> ticket(UUID id, int user) {
    var row =
        repository.findTicket(id, user).stream()
            .findFirst()
            .orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "Reservation not found or expired"));
    row.put("items", MenuItem.cart(row));
    row.put("gst", Receipt.of(row));
    int site = (int) row.get("theatre");
    stock.prepare(site, false);
    if (row.get("confirmed") != null && repository.foodLines(id).isEmpty())
      row.put("menu", MenuItem.items);
    else row.put("menu", stock.list(site, id));
    row.put("gateway", gateway.enabled());
    row.put("mail", mail.enabled());
    if (mail.enabled()) {
      String account = repository.customerEmail(user);
      String recipient = mail.recipient(account);
      row.put("email_target", recipient.equals(account) ? account : "Configured demo inbox");
    }
    return row;
  }

  public Map<?, ?> detail(UUID id, int user) {
    return ticket(id, user);
  }

  public List<?> history(int user) {
    return repository.history(user);
  }

  public Map<String, Object> page(int user, int page, int size, String status, String search) {
    if (page < 0 || page > 100000 || size < 1 || size > 50 || search.length() > 100)
      throw new ResponseStatusException(BAD_REQUEST, "Invalid page or search length");

    BookingStatus selection =
        Arrays.stream(BookingStatus.values())
            .filter(option -> option.label().equals(status))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Unknown booking status"));
    // One extra row determines whether another page is available.
    var rows = repository.page(user, search.strip(), size + 1, page * size, selection);
    return Map.of(
        "page",
        page,
        "size",
        size,
        "hasMore",
        rows.size() > size,
        "items",
        rows.subList(0, Math.min(size, rows.size())));
  }

  public int owned(UUID id, int user) {
    var rows = repository.ownedShow(id, user);
    if (rows.isEmpty()) throw new ResponseStatusException(NOT_FOUND, "Reservation not found");
    return rows.get(0);
  }

  @Transactional
  public Map<?, ?> extras(UUID id, int user, BookingExtras extras) {
    int base = lock(owned(id, user));
    var labels = Arrays.asList(ticket(id, user).get("seats").toString().split(", "));
    var cart =
        extras.items() == null ? new HashMap<String, Integer>() : new HashMap<>(extras.items());
    MenuItem.sum(cart);
    int combo = cart.getOrDefault("combo", extras.combo());
    cart.put("combo", combo);
    int venue = repository.theatre(id);
    int food = stock.reserve(venue, id, cart);
    cart.remove("combo");
    var price = Pricing.calculate(base, labels, combo, extras.code());
    if (repository.updateExtras(
            price.combo(),
            price.discount(),
            price.discount() > 0 ? extras.code().trim().toUpperCase(Locale.ROOT) : null,
            MenuItem.json(cart),
            food - 220 * combo,
            id)
        == 0) throw new ResponseStatusException(CONFLICT, "Hold expired or already confirmed");
    return ticket(id, user);
  }

  @Transactional
  public Map<?, ?> confirm(UUID id, int user, PaymentProof proof) {
    int show = owned(id, user);
    lock(show);
    var current = ticket(id, user);
    if (current.get("confirmed") == null && gateway.enabled())
      gateway.verify(repository.gatewayOrder(id), proof, (int) current.get("total"));
    if (current.get("cancelled") != null)
      throw new ResponseStatusException(CONFLICT, "Booking cancelled");
    if (current.get("confirmed") != null) return current;
    if (!gateway.enabled() && Boolean.TRUE.equals(repository.hasGatewayOrder(id)))
      throw new ResponseStatusException(CONFLICT, "Restore the test gateway or release this hold.");
    if (!finish(
        id,
        show,
        (int) current.get("theatre"),
        user,
        gateway.enabled() ? proof.razorpay_payment_id() : null))
      throw new ResponseStatusException(
          CONFLICT, "Hold expired. Check My bookings for any pending test refund.");
    return ticket(id, user);
  }

  private boolean finish(UUID id, int show, int theatre, int user, String payment) {
    stock.prepare(theatre, true);
    if (repository.confirm(payment, id, user) == 0) return false;
    if (payment != null) repository.capturePayment(id);
    if (mail.enabled()) repository.queueTicket(id);
    events.publishEvent(new SeatsChanged(show));
    return true;
  }

  // Only called with a matching authenticated capture. Take the same lock as regular confirmation.
  @Transactional
  public void reconcile(PaymentOrder row, String payment) {
    var id = row.booking();
    int show = row.showing(), user = row.payer(), amount = row.paise();
    var order = row.orderId();
    repository.lockShow(show);
    var active = repository.lockOpenOrder(order);
    if (active.isEmpty()) return;
    var available = repository.activeCheckout(id, user, order, amount);
    if (!available.isEmpty() && finish(id, show, available.get(0), user, payment)) return;
    refunds.enqueue(id, user, payment, amount, "Late or replaced checkout");
    repository.markRefund(order);
  }

  @Transactional
  public void release(UUID id, int user) {
    int show = owned(id, user);
    lock(show);
    if (repository.release(id, user) == 0)
      throw new ResponseStatusException(CONFLICT, "Cannot release this reservation");
    events.publishEvent(new SeatsChanged(show));
  }

  @Transactional
  public Map<?, ?> cancel(UUID id, int user) {
    int show = owned(id, user);
    lock(show);
    if (repository.cancel(id) == 0)
      throw new ResponseStatusException(
          CONFLICT, "Only unused tickets more than two hours before showtime can be cancelled");
    var booking = repository.refundDetails(id);
    refunds.enqueue(
        id,
        user,
        (String) booking.get("payment_ref"),
        (int) booking.get("paise"),
        "Cancelled booking");
    repository.releaseSeats(id);
    events.publishEvent(new SeatsChanged(show));
    return ticket(id, user);
  }
}
