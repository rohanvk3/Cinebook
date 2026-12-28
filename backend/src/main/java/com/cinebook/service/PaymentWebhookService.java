package com.cinebook.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.PAYLOAD_TOO_LARGE;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import com.cinebook.config.MailSettings;
import com.cinebook.integration.RazorpayClient;
import com.cinebook.repository.PaymentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentWebhookService {

  private final String secret;
  private final RazorpayClient gateway;
  private final BookingService bookings;
  private final MailSettings mail;
  private final ObjectMapper mapper;
  private final PaymentRepository repository;

  private final BookingNotice notices;

  PaymentWebhookService(
      BookingNotice notices,
      @Value("${RAZORPAY_WEBHOOK_SECRET:}") String secret,
      RazorpayClient gateway,
      BookingService bookings,
      MailSettings mail,
      ObjectMapper mapper,
      PaymentRepository repository) {
    this.notices = notices;
    this.secret = secret;
    this.gateway = gateway;
    this.bookings = bookings;
    this.mail = mail;
    this.mapper = mapper;
    this.repository = repository;
  }

  static boolean signed(String key, byte[] raw, String signature) {
    if (key.isBlank() || signature == null || signature.length() != 64) return false;
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      return MessageDigest.isEqual(mac.doFinal(raw), HexFormat.of().parseHex(signature));
    } catch (Exception ex) {
      return false;
    }
  }

  public Map<String, Object> status() {
    return Map.of(
        "enabled", gateway.enabled() && !secret.isBlank(), "received", repository.eventCount());
  }

  @Transactional
  public Map<String, String> receive(byte[] raw, String signature, String eventId) {
    if (!gateway.enabled() || secret.isBlank())
      throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Test webhook disabled");
    if (raw.length > 262144) throw new ResponseStatusException(PAYLOAD_TOO_LARGE);
    if (!signed(secret, raw, signature))
      throw new ResponseStatusException(UNAUTHORIZED, "Invalid webhook signature");
    if (eventId == null || eventId.isBlank() || eventId.length() > 180)
      throw new ResponseStatusException(BAD_REQUEST, "Missing event ID");
    JsonNode event;
    try {
      event = mapper.readTree(raw);
    } catch (Exception e) {
      throw new ResponseStatusException(BAD_REQUEST, "Invalid JSON");
    }
    String kind = event.path("event").asText();
    if (!Set.of("payment.captured", "payment.failed", "refund.processed", "refund.failed")
        .contains(kind)) return Map.of("result", "ignored");
    if (repository.saveEvent(eventId, kind) == 0) return Map.of("result", "duplicate");
    JsonNode payload = event.path("payload");
    boolean updated =
        kind.startsWith("refund.")
            ? refund(kind, payload.path("refund").path("entity"))
            : payment(kind, payload.path("payment").path("entity"));
    return Map.of("result", updated ? "accepted" : "ignored");
  }

  private boolean payment(String kind, JsonNode p) {
    String order = p.path("order_id").asText("");
    var orders = repository.findOrder(order);
    if (orders.isEmpty()) return false;
    var row = orders.get(0);
    int paise = row.paise();
    if (!p.path("amount").isIntegralNumber()
        || p.path("amount").asLong() != paise
        || !"INR".equals(p.path("currency").asText())) return false;
    if (kind.equals("payment.failed")) {
      return ("failed".equals(p.path("status").asText()) && repository.markFailed(order) > 0);
    }
    if (!RazorpayClient.matches(p, order, paise)) return false;
    bookings.reconcile(row, p.path("id").asText());
    return true;
  }

  private boolean refund(String kind, JsonNode r) {
    String state = kind.equals("refund.processed") ? "PROCESSED" : "FAILED";
    if (!r.path("status").asText().equals(state.toLowerCase(Locale.ROOT))
        || !"INR".equals(r.path("currency").asText())
        || !r.path("amount").isIntegralNumber()) return false;
    String provider = r.path("id").asText();
    if (!provider.matches("rfnd_[A-Za-z0-9]+")) return false;
    var ids =
        repository.applyRefund(
            state,
            provider,
            r.path("payment_id").asText(),
            r.path("amount").asLong(),
            r.path("receipt").asText());
    if (mail.enabled()) for (UUID id : ids) notices.enqueue(id, state);
    return !ids.isEmpty();
  }
}
