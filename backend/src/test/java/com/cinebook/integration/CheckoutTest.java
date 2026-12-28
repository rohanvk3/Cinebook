package com.cinebook.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cinebook.dto.PaymentProof;
import com.cinebook.dto.Receipt;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CheckoutTest {

  @Test
  void liveAndIncompleteKeysAreRejected() {
    assertThrows(
        IllegalStateException.class, () -> new RazorpayClient("rzp_live_fixture", "example"));
    assertThrows(IllegalStateException.class, () -> new RazorpayClient("rzp_test_fixture", ""));
    assertFalse(new RazorpayClient("", "").enabled());
    assertTrue(new RazorpayClient("rzp_test_fixture", "test-secret").enabled());
  }

  @Test
  void inclusiveRates() {
    var r =
        Receipt.of(
            Map.of(
                "price",
                100,
                "subtotal",
                270,
                "seats",
                "A1, D3",
                "discount",
                27,
                "fee",
                40,
                "combo",
                0,
                "food_extra",
                0));
    assertEquals(5, r.lines().get(0).rate());
    assertEquals(18, r.lines().get(1).rate());
    assertEquals(9000, r.lines().get(0).gross());
    assertEquals(28300, r.taxable() + r.cgst() + r.sgst());
  }

  @Test
  void rejectInvalidPaymentProof() {
    assertFalse(RazorpayClient.validSignature("test", "order_1", null));
    assertFalse(
        RazorpayClient.validSignature(
            "test", "order_1", new PaymentProof("order_1", "pay_a", "00")));
  }
}
