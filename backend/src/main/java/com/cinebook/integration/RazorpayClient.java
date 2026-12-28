package com.cinebook.integration;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;

import com.cinebook.dto.PaymentProof;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
public final class RazorpayClient {

  private final String key;

  public String keyId() {
    return key;
  }

  private final String secret;

  public RazorpayClient(
      @Value("${RAZORPAY_KEY_ID:}") String key, @Value("${RAZORPAY_KEY_SECRET:}") String secret) {
    this.key = key.strip();
    this.secret = secret.strip();
    if (enabled() && (!this.key.startsWith("rzp_test_") || this.secret.isEmpty()))
      throw new IllegalStateException("Set a matched Razorpay TEST key pair or remove both keys.");
  }

  public boolean enabled() {
    return !key.isEmpty() || !secret.isEmpty();
  }

  public boolean check() {
    if (!enabled()) return false;
    try {
      var response = client().get().uri("/orders?count=1").retrieve().body(JsonNode.class);
      return response != null && response.path("items").isArray();
    } catch (Exception e) {
      return false;
    }
  }

  public RestClient client() {
    var factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(4000);
    factory.setReadTimeout(8000);
    return RestClient.builder()
        .requestFactory(factory)
        .baseUrl("https://api.razorpay.com/v1")
        .defaultHeaders(h -> h.setBasicAuth(key, secret))
        .build();
  }

  static boolean validSignature(String secret, String order, PaymentProof proof) {
    if (proof == null
        || order == null
        || !order.equals(proof.razorpay_order_id())
        || proof.razorpay_payment_id() == null
        || !proof.razorpay_payment_id().matches("pay_[a-zA-Z0-9]+")
        || proof.razorpay_signature() == null) return false;
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      return MessageDigest.isEqual(
          mac.doFinal((order + "|" + proof.razorpay_payment_id()).getBytes(StandardCharsets.UTF_8)),
          HexFormat.of().parseHex(proof.razorpay_signature()));
    } catch (Exception ex) {
      return false;
    }
  }

  public void verify(String order, PaymentProof proof, int total) {
    if (!validSignature(secret, order, proof))
      throw new ResponseStatusException(BAD_REQUEST, "Payment verification failed");
    JsonNode payment;
    try {
      payment =
          client()
              .get()
              .uri("/payments/{payment}", proof.razorpay_payment_id())
              .retrieve()
              .body(JsonNode.class);
    } catch (Exception ex) {
      throw new ResponseStatusException(BAD_GATEWAY, "Could not verify the test payment");
    }
    if (!matches(payment, order, total * 100)
        || !proof.razorpay_payment_id().equals(payment.path("id").asText()))
      throw new ResponseStatusException(
          CONFLICT, "No matching captured test payment. Check My bookings before retrying.");
  }

  public static boolean matches(JsonNode payment, String order, int paise) {
    return (payment != null
        && order.equals(payment.path("order_id").asText())
        && payment.path("id").asText().matches("pay_[a-zA-Z0-9]+")
        && "captured".equals(payment.path("status").asText())
        && "INR".equals(payment.path("currency").asText())
        && payment.path("amount").asLong() == paise);
  }
}
