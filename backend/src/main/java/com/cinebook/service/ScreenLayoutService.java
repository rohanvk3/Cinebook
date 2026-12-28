package com.cinebook.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import com.cinebook.dto.ScreenPlan;
import com.cinebook.repository.ScreenLayoutRepository;
import com.cinebook.security.VenueAccess;
import com.cinebook.util.SeatLayout;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ScreenLayoutService {

  private final VenueAccess access;

  private final ScreenLayoutRepository repository;

  ScreenLayoutService(VenueAccess access, ScreenLayoutRepository repository) {
    this.access = access;
    this.repository = repository;
  }

  public ScreenPlan get(int theatre, int screen) {
    access.restrict(theatre);
    return new ScreenPlan(
        repository.findLayout(theatre, screen).stream().findFirst().orElse(SeatLayout.DEFAULT));
  }

  @Transactional
  public Map<?, ?> update(int theatre, int screen, ScreenPlan plan) {
    access.restrict(theatre);
    int n = SeatLayout.capacity(plan.layout());
    if (screen < 1 || screen > 50 || repository.lockTheatre(theatre).isEmpty())
      throw new ResponseStatusException(BAD_REQUEST, "Select a cinema and screen 1–50");
    repository.save(theatre, screen, plan.layout(), n);
    // Take show locks before inspecting reservation state in a fresh READ COMMITTED statement.
    repository.lockUpcoming(theatre, screen);
    int changed = repository.applyToEmptyShows(plan.layout(), n, theatre, screen);
    return Map.of("updated", changed, "capacity", n);
  }
}
