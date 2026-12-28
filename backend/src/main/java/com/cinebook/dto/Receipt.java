package com.cinebook.dto;

import com.cinebook.util.Pricing;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public record Receipt(List<Line> lines, long taxable, long cgst, long sgst) {
  public record Line(String label, int rate, long gross, long tax) {}

  // All fields in paise. Round each rate bucket once; the state share takes the odd paise.
  static Line line(String label, int rate, long gross) {
    long tax =
        BigDecimal.valueOf(gross * rate)
            .divide(BigDecimal.valueOf(100 + rate), 0, RoundingMode.HALF_UP)
            .longValueExact();
    return new Line(label, rate, gross, tax);
  }

  public static Receipt of(Map<String, Object> t) {
    int base = (int) t.get("price");
    int low =
        Arrays.stream(t.get("seats").toString().split(", "))
            .mapToInt(
                x -> {
                  int price = Pricing.calculate(base, List.of(x), 0, "").subtotal();
                  return price <= 100 ? price : 0;
                })
            .sum();
    int subtotal = (int) t.get("subtotal"), discount = (int) t.get("discount");
    long gross = (subtotal - discount) * 100L;
    long reduced = Math.round((gross * low) / (double) subtotal);
    List<Line> lines =
        List.of(
                line("Tickets", 5, reduced),
                line("Tickets", 18, gross - reduced),
                line("Booking fee", 18, (int) t.get("fee") * 100L),
                line(
                    "Food & drinks",
                    5,
                    ((int) t.get("food_extra") + 220 * (int) t.get("combo")) * 100L))
            .stream()
            .filter(l -> l.gross > 0)
            .toList();
    long tax = lines.stream().mapToLong(Line::tax).sum();
    return new Receipt(
        lines, lines.stream().mapToLong(Line::gross).sum() - tax, tax / 2, tax - tax / 2);
  }
}
