package com.cinebook.util;

import java.time.Instant;
import java.time.ZoneId;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class ShowRates {

  private ShowRates() {}

  // Apply the higher uplift only. Prices freeze when the show is published.
  public static int price(Instant starts, int base, int weekend, int evening) {
    var time = starts.atZone(ZoneId.of("Asia/Kolkata"));
    int uplift =
        Math.max(
            time.getDayOfWeek().getValue() >= 6 ? weekend : 0,
            time.getHour() >= 18 && time.getHour() < 22 ? evening : 0);
    int result = (base * (100 + uplift) + 50) / 100;
    if (result > 10000)
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Adjusted ticket price exceeds ₹10,000");
    return result;
  }
}
