package com.cinebook.service;

import static org.springframework.http.HttpStatus.CONFLICT;

import com.cinebook.config.MailSettings;
import com.cinebook.integration.RazorpayClient;
import com.cinebook.repository.RefundRepository;
import com.fasterxml.jackson.databind.JsonNode;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RefundService {

  private final RefundRepository repository;
  private final RazorpayClient gateway;

  private final MailSettings mail;

  private final BookingNotice notices;

  RefundService(
      BookingNotice notices,
      RazorpayClient gateway,
      RefundRepository repository,
      MailSettings mail) {
    this.notices = notices;
    this.mail = mail;
    this.gateway = gateway;
    this.repository = repository;
  }

  // Durable in the same transaction as cancellation or late-payment reconciliation.
  public void enqueue(UUID booking, int user, String payment, int paise, String reason) {
    UUID refund = UUID.randomUUID();
    int created =
        repository.insert(
            refund,
            booking,
            user,
            payment == null ? "demo_" + booking : payment,
            paise,
            reason,
            payment == null ? "SIMULATED" : "QUEUED");
    if (created == 1 && mail.enabled() && reason.equals("Cancelled booking"))
      notices.enqueue(refund, payment == null ? "SIMULATED" : "CANCELLED");
  }

  record Result(String id, String state) {}

  static Result submit(RestClient client, UUID id, String payment, int amount, String provider) {
    JsonNode response =
        provider == null
            ? client
                .post()
                .uri("/payments/{payment}/refund", payment)
                .header("X-Refund-Idempotency", id.toString())
                .body(Map.of("amount", amount, "speed", "normal", "receipt", id.toString()))
                .retrieve()
                .body(JsonNode.class)
            : client
                .get()
                .uri("/payments/{payment}/refunds/{refund}", payment, provider)
                .retrieve()
                .body(JsonNode.class);
    if (response == null
        || !payment.equals(response.path("payment_id").asText())
        || !response.path("id").asText().matches("rfnd_[a-zA-Z0-9]+")
        || (provider != null && !provider.equals(response.path("id").asText()))
        || !response.path("currency").asText().equals("INR")
        || amount != response.path("amount").asInt())
      throw new IllegalStateException("Refund mismatch");
    String state =
        switch (response.path("status").asText()) {
          case "processed" -> "PROCESSED";
          case "pending" -> "PENDING";
          case "failed" -> "FAILED";
          default -> "REVIEW";
        };
    return new Result(response.path("id").asText(), state);
  }

  @Scheduled(fixedDelay = 5000, initialDelay = 5000)
  @Transactional
  public void dispatch() {
    if (!gateway.enabled()) return;
    var jobs = repository.nextRefund();
    if (jobs.isEmpty()) return;
    var job = jobs.get(0);
    var id = job.id();
    String provider = job.providerId();
    String state;
    try {
      var result = submit(gateway.client(), id, job.payment(), job.paise(), provider);
      provider = result.id;
      state = result.state;
    } catch (RuntimeException ex) {
      state = "RETRY";
    }
    if (job.attempts() >= 9 && List.of("PENDING", "RETRY").contains(state)) state = "REVIEW";
    repository.updateState(state, provider, id);
    if (mail.enabled() && Set.of("PROCESSED", "FAILED", "REVIEW").contains(state))
      notices.enqueue(id, state);
  }

  public List<?> own(Principal p) {
    return repository.byCustomer(Integer.valueOf(p.getName()));
  }

  public List<?> all() {
    return repository.all();
  }

  public void retry(UUID id) {
    if (repository.retry(id) == 0)
      throw new ResponseStatusException(CONFLICT, "Only unresolved refunds can be checked again.");
  }
}
