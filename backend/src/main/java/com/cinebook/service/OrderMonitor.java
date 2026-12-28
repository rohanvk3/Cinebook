package com.cinebook.service;

import com.cinebook.integration.RazorpayClient;
import com.cinebook.repository.PaymentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class OrderMonitor {

  private final PaymentRepository repository;
  private final RazorpayClient gateway;
  private final BookingService booking;

  OrderMonitor(RazorpayClient gateway, PaymentRepository repository, BookingService booking) {
    this.gateway = gateway;
    this.repository = repository;
    this.booking = booking;
  }

  // Recover from a missing browser callback. Never trust a client-supplied failure or payment
  // status.
  @Scheduled(fixedDelay = 5000, initialDelay = 10000)
  public void poll() {
    if (!gateway.enabled()) return;
    var rows = repository.nextOrder();
    if (rows.isEmpty()) return;
    var row = rows.get(0);
    String order = row.orderId();
    String state = "OPEN";
    try {
      var data =
          gateway
              .client()
              .get()
              .uri("/orders/{order}/payments", order)
              .retrieve()
              .body(JsonNode.class);
      for (var item : data.required("items")) {
        if (!order.equals(item.path("order_id").asText())) continue;
        if ("failed".equals(item.path("status").asText())) state = "FAILED";
        if ("captured".equals(item.path("status").asText())) {
          if (RazorpayClient.matches(item, order, row.paise())) {
            booking.reconcile(row, item.path("id").asText());
            return;
          }
          state = "REVIEW";
          break;
        }
      }
    } catch (RuntimeException e) {
      state = "RETRY";
    }
    repository.reschedule(state, order);
  }
}
