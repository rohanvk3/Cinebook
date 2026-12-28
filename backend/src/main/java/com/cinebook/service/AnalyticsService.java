package com.cinebook.service;

import com.cinebook.repository.AnalyticsRepository;
import com.cinebook.security.VenueAccess;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AnalyticsService {

  private final VenueAccess access;

  private final AnalyticsRepository repository;

  AnalyticsService(VenueAccess access, AnalyticsRepository repository) {
    this.access = access;
    this.repository = repository;
  }

  // Group by purchase date in India. Cancellations reverse the original day's sale.
  public Map<String, Object> report(int days, Integer theatre) {
    if (days != 7 && days != 30)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose 7 or 30 days");
    theatre = access.restrict(theatre);
    var rows = repository.dailyReport(days, theatre);
    return Map.of("rows", rows);
  }
}
