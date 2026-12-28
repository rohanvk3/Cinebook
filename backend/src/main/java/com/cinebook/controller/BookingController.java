package com.cinebook.controller;

import com.cinebook.dto.BookingExtras;
import com.cinebook.dto.PaymentProof;
import com.cinebook.dto.SeatSelection;
import com.cinebook.service.BookingService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class BookingController {

  private final BookingService service;

  BookingController(BookingService service) {
    this.service = service;
  }

  private int user(Principal principal) {
    return Integer.parseInt(principal.getName());
  }

  @GetMapping("/public/shows/{show}/seats")
  public List<?> seats(@PathVariable int show) {
    return service.seats(show);
  }

  @GetMapping("/public/shows/{show}/seat-map")
  public Map<?, ?> seatMap(@PathVariable int show) {
    return service.seatMap(show);
  }

  @PostMapping("/shows/{show}/holds")
  public Map<?, ?> hold(@PathVariable int show, Principal p, @RequestBody SeatSelection selection) {
    return service.hold(show, user(p), selection);
  }

  @GetMapping("/bookings/{id}")
  public Map<?, ?> detail(@PathVariable UUID id, Principal p) {
    return service.detail(id, user(p));
  }

  @GetMapping("/bookings")
  public List<?> history(Principal p) {
    return service.history(user(p));
  }

  @GetMapping("/bookings/page")
  public Map<String, Object> page(
      Principal p,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "All") String status,
      @RequestParam(defaultValue = "") String search) {
    return service.page(user(p), page, size, status, search);
  }

  @PutMapping("/holds/{id}")
  public Map<?, ?> extras(@PathVariable UUID id, Principal p, @RequestBody BookingExtras extras) {
    return service.extras(id, user(p), extras);
  }

  @PostMapping("/holds/{id}/confirm")
  public Map<?, ?> confirm(
      @PathVariable UUID id, Principal p, @RequestBody(required = false) PaymentProof proof) {
    return service.confirm(id, user(p), proof);
  }

  @DeleteMapping("/holds/{id}")
  public void release(@PathVariable UUID id, Principal p) {
    service.release(id, user(p));
  }

  @PostMapping("/bookings/{id}/cancel")
  public Map<?, ?> cancel(@PathVariable UUID id, Principal p) {
    return service.cancel(id, user(p));
  }
}
