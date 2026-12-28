package com.cinebook.service;

import com.cinebook.repository.ScreenLayoutRepository;
import com.cinebook.util.SeatLayout;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Install maps only for the sample venues. Staff edits always take priority. */
@Service
public class SampleScreens {
  private final ScreenLayoutRepository repository;

  public SampleScreens(ScreenLayoutRepository repository) {
    this.repository = repository;
  }

  private static final List<String> VENUES =
      List.of(
          "Cinehouse Z Square",
          "Regal South",
          "Starline Cinemas",
          "Vista Galleria",
          "Skyline Multiplex",
          "The Grand Cinema",
          "Silver Plaza",
          "Capitol Cinemas",
          "Acme Screens",
          "Marina Cinemas",
          "Orchid Cinemas");

  private static final List<String> PLANS =
      List.of(
          "011111111110/111111111111/111111111111/WC11111111CW/111111111111/111111111111/11111111/11111111",
          "01111110/11111111/11111111/WC111111/11111111/11111111/111111/111111",
          "0111111110/1111111111/1111111111/WC111111CW/1111111111/1111111111/11111111/11111111",
          "00111111111100/01111111111110/11111111111111/WC1111111111CW/11111111111111/11111111111111/1111111111/1111111111");

  @Transactional
  public void install() {
    var missing = repository.sampleScreens();
    for (var entry : missing) {
      int venue = VENUES.indexOf(entry.get("name"));
      if (venue < 0) continue;
      int theatre = (int) entry.get("id"), screen = (int) entry.get("screen");
      String layout = PLANS.get((venue + screen - 1) % PLANS.size());
      int capacity = SeatLayout.capacity(layout);
      if (repository.install(theatre, screen, layout, capacity) == 0) continue;
      // Wait for any in-flight holds, then take a fresh snapshot of reservations.
      repository.lockUnconfiguredShows(theatre, screen, SeatLayout.DEFAULT);
      repository.applySample(layout, capacity, theatre, screen, SeatLayout.DEFAULT);
    }
  }
}
