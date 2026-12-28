package com.cinebook.controller;

import com.cinebook.service.PaymentWebhookService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "payment-webhook")
public class PaymentWebhookController {
  private final PaymentWebhookService service;

  public PaymentWebhookController(PaymentWebhookService service) {
    this.service = service;
  }

  @GetMapping("/api/admin/razorpay/webhook")
  public Map<String, Object> status() {
    return service.status();
  }

  @PostMapping("/api/public/razorpay/webhook")
  public Map<String, String> receive(
      @RequestBody byte[] raw,
      @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature,
      @RequestHeader(value = "X-Razorpay-Event-Id", required = false) String eventId) {
    return service.receive(raw, signature, eventId);
  }
}
