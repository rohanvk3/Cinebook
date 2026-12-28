package com.cinebook.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class PricingTest {

  @Test
  void mixedClasses() {
    var p = Pricing.calculate(150, List.of("A1", "D2", "H7"), 1, "cine10");
    assertEquals(670, p.subtotal());
    assertEquals(883, p.total());
  }

  @Test
  void maximumDiscount() {
    assertEquals(100, Pricing.calculate(500, List.of("H1", "G2"), 0, "CINE10").discount());
  }

  @Test
  void invalidExtras() {
    assertThrows(ResponseStatusException.class, () -> Pricing.calculate(1, List.of("A1"), -1, ""));
    assertThrows(
        ResponseStatusException.class, () -> Pricing.calculate(1, List.of("A1"), 1, "FREE"));
  }
}
