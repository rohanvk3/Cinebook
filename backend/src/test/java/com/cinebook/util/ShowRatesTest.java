package com.cinebook.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ShowRatesTest {

  @Test
  void peakBoundariesUseIndiaTime() {
    assertEquals(100, ShowRates.price(Instant.parse("2026-12-25T12:29:00Z"), 100, 30, 20));
    assertEquals(120, ShowRates.price(Instant.parse("2026-12-25T12:30:00Z"), 100, 30, 20));
    assertEquals(100, ShowRates.price(Instant.parse("2026-12-25T16:30:00Z"), 100, 30, 20));
  }

  @Test
  void higherPercentageWinsAndRoundsHalfUp() {
    assertEquals(137, ShowRates.price(Instant.parse("2026-12-26T13:00:00Z"), 105, 30, 20));
    assertEquals(130, ShowRates.price(Instant.parse("2026-12-25T19:00:00Z"), 100, 30, 20));
  }

  @Test
  void rejectOverflow() {
    assertThrows(
        ResponseStatusException.class,
        () -> ShowRates.price(Instant.parse("2026-12-26T13:00:00Z"), 8000, 30, 20));
  }
}
