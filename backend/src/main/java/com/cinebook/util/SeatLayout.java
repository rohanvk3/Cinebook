package com.cinebook.util;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import java.util.Collections;
import org.springframework.web.server.ResponseStatusException;

public final class SeatLayout {

  private SeatLayout() {}

  public static final String DEFAULT = String.join("/", Collections.nCopies(8, "1111111111"));

  public static int capacity(String layout) {
    if (layout == null || !layout.matches("[01WC]{4,14}(/[01WC]{4,14}){7}"))
      throw new ResponseStatusException(BAD_REQUEST, "Use eight rows of 4 to 14 positions");
    // W is a wheelchair bay and C is a companion seat. Both have ticket labels.
    int count = layout.replaceAll("[^1WC]", "").length();
    if (count == 0) throw new ResponseStatusException(BAD_REQUEST, "Enable at least one seat");
    return count;
  }

  public static boolean contains(String layout, String label) {
    if (label == null || !label.matches("[A-H]([1-9]|1[0-4])")) return false;
    var row = layout.split("/")[label.charAt(0) - 'A'];
    int i = Integer.parseInt(label.substring(1)) - 1;
    return i < row.length() && "1WC".indexOf(row.charAt(i)) >= 0;
  }
}
