package com.cinebook.util;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import java.util.List;
import java.util.Locale;
import org.springframework.web.server.ResponseStatusException;

public record Pricing(int subtotal, int fee, int combo, int discount) {
  public static Pricing calculate(int base, List<String> labels, int combos, String code) {
    if (combos < 0 || combos > 6)
      throw new ResponseStatusException(BAD_REQUEST, "Select up to 6 combos");
    int subtotal =
        labels.stream()
            .mapToInt(
                label ->
                    base
                        + switch (label.charAt(0)) {
                          case 'G', 'H' -> 150;
                          case 'D', 'E', 'F' -> 70;
                          default -> 0;
                        })
            .sum();
    int discount =
        switch (code == null ? "" : code.trim().toUpperCase(Locale.ROOT)) {
          case "" -> 0;
          case "CINE10" -> Math.min(100, subtotal / 10);
          case "GROUP15" -> {
            if (labels.size() < 3)
              throw new ResponseStatusException(BAD_REQUEST, "GROUP15 requires at least 3 seats");
            yield Math.min(200, (subtotal * 15) / 100);
          }
          case "FLAT75" -> {
            if (subtotal < 500)
              throw new ResponseStatusException(BAD_REQUEST, "FLAT75 requires ₹500 in seats");
            yield 75;
          }
          default -> throw new ResponseStatusException(BAD_REQUEST, "Invalid offer code");
        };
    return new Pricing(subtotal, 20 * labels.size(), combos, discount);
  }

  int total() {
    return subtotal + fee + 220 * combo - discount;
  }
}
