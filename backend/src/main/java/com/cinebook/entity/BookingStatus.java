package com.cinebook.entity;

public enum BookingStatus {
  ALL("All"),
  ON_HOLD("On hold"),
  CANCELLED("Cancelled"),
  CHECKED_IN("Checked in"),
  CONFIRMED("Confirmed"),
  PAST("Past");
  private final String label;

  BookingStatus(String label) {
    this.label = label;
  }

  public String label() {
    return label;
  }
}
