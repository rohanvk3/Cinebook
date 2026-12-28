package com.cinebook.service;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.CONFLICT;

import com.cinebook.integration.RazorpayClient;
import com.cinebook.repository.PaymentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RazorpayService {

  private final BookingService bookings;
  private final RazorpayClient gateway;
  private final PaymentRepository repository;

  RazorpayService(BookingService bookings, PaymentRepository repository, RazorpayClient gateway) {
    this.bookings = bookings;
    this.repository = repository;
    this.gateway = gateway;
  }

  @Transactional
  public Map<?, ?> create(UUID id, Principal principal) {
    if (!gateway.enabled()) throw new ResponseStatusException(CONFLICT, "Test gateway disabled");
    int user = Integer.parseInt(principal.getName());
    bookings.lock(bookings.owned(id, user));
    var rows = repository.activeHold(id);
    if (rows.isEmpty()) throw new ResponseStatusException(CONFLICT, "Hold inactive");
    var row = rows.get(0);
    String order = (String) row.get("gateway_order");
    int amount = (int) row.get("amount") * 100;
    if (order == null) {
      try {
        var created =
            gateway
                .client()
                .post()
                .uri("/orders")
                .body(
                    Map.of(
                        "amount",
                        amount,
                        "currency",
                        "INR",
                        "receipt",
                        UUID.randomUUID().toString()))
                .retrieve()
                .body(JsonNode.class);
        order = created.required("id").asText();
        if (!order.matches("order_[a-zA-Z0-9]+")
            || created.path("amount").asInt() != amount
            || !"INR".equals(created.path("currency").asText()))
          throw new IllegalArgumentException("Invalid gateway order");
      } catch (Exception e) {
        throw new ResponseStatusException(
            BAD_GATEWAY,
            "Could not create a test order. Check the Razorpay connection in Admin →"
                + " Integrations.");
      }
      repository.linkOrder(order, id);
    }
    repository.saveOrder(order, amount, id);
    return Map.of(
        "order_id",
        order,
        "amount",
        amount,
        "key",
        gateway.keyId(),
        "currency",
        "INR",
        "name",
        "CineBook");
  }

  public List<?> payments() {
    return repository.recentOrders();
  }

  @Transactional
  public Map<?, ?> failed(UUID id, Principal principal) {
    int user = Integer.parseInt(principal.getName());
    bookings.lock(bookings.owned(id, user));
    if (gateway.enabled() || repository.markPaymentFailed(id) == 0)
      throw new ResponseStatusException(CONFLICT, "An active demo hold is required.");
    return bookings.ticket(id, user);
  }
}
