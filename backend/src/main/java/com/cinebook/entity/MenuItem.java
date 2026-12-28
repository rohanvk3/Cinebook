package com.cinebook.entity;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.springframework.web.server.ResponseStatusException;

public record MenuItem(String id, String name, int price, String category) {
  public static final List<MenuItem> items =
      List.of(
          new MenuItem("combo", "Popcorn & cola", 220, "Combos"),
          new MenuItem("popcorn", "Butter popcorn", 140, "Snacks"),
          new MenuItem("nachos", "Nachos & dip", 165, "Snacks"),
          new MenuItem("pizza", "Margherita pizza", 245, "Snacks"),
          new MenuItem("burger", "Veggie burger", 175, "Snacks"),
          new MenuItem("fries", "French fries", 105, "Snacks"),
          new MenuItem("cola", "Fountain cola", 90, "Drinks"),
          new MenuItem("lime", "Fresh lime soda", 110, "Drinks"),
          new MenuItem("brownie", "Brownie sundae", 155, "Desserts"));
  private static final ObjectMapper mapper = new ObjectMapper();

  public static int sum(Map<String, Integer> cart) {
    int total = 0;
    for (var line : cart.entrySet()) {
      MenuItem item =
          items.stream()
              .filter(i -> i.id.equals(line.getKey()))
              .findFirst()
              .orElseThrow(() -> new ResponseStatusException(BAD_REQUEST, "Unknown menu item"));
      Integer n = line.getValue();
      if (n == null || n < 0 || n > 6)
        throw new ResponseStatusException(BAD_REQUEST, "Choose 0 to 6 per item");
      total += n * item.price;
    }
    return total;
  }

  public static String json(Map<String, Integer> cart) {
    try {
      return mapper.writeValueAsString(cart);
    } catch (Exception e) {
      throw new IllegalArgumentException(e);
    }
  }

  public static Map<String, Integer> cart(Map<String, Object> ticket) {
    try {
      Map<String, Integer> c =
          mapper.readValue(
              ticket.get("snacks").toString(),
              new com.fasterxml.jackson.core.type.TypeReference<Map<String, Integer>>() {});
      c.put("combo", (int) ticket.get("combo"));
      return c;
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }
}
