package com.cinebook.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class WebhookTest {

  // RFC 4231 HMAC-SHA256 test case 2.
  private static final byte[] body =
      "what do ya want for nothing?".getBytes(StandardCharsets.UTF_8);
  private static final String mac =
      "5bdcc146bf60754e6a042426089575c75a003f089d2739839dec58b964ec3843";

  @Test
  void acceptsSignedBytes() {
    assertTrue(PaymentWebhookService.signed("Jefe", body, mac));
  }

  @Test
  void rejectsModifiedBodyAndMissingSecrets() {
    assertFalse(
        PaymentWebhookService.signed(
            "Jefe", "what do ya want for nothing? ".getBytes(StandardCharsets.UTF_8), mac));
    assertFalse(PaymentWebhookService.signed("other", body, mac));
    assertFalse(PaymentWebhookService.signed("", body, mac));
    assertFalse(PaymentWebhookService.signed("Jefe", body, null));
    assertFalse(PaymentWebhookService.signed("Jefe", body, "!".repeat(64)));
  }
}
