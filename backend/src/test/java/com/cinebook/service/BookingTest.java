package com.cinebook.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class BookingTest {

  @Test
  void boundaries() {
    assertTrue(BookingService.valid(List.of("A1", "H10")));
    assertFalse(BookingService.valid(List.of("A0")));
    assertFalse(BookingService.valid(List.of("I1")));
  }

  @Test
  void duplicates() {
    assertFalse(BookingService.valid(List.of("A1", "A1")));
  }

  @Test
  void limits() {
    assertFalse(BookingService.valid(List.of()));
    assertFalse(
        BookingService.valid(List.of("A1", "A2", "A3", "A4", "A5", "A6", "A7", "A8", "A9")));
  }
}
