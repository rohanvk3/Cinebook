package com.cinebook.controller;

import com.cinebook.service.TicketDeliveryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "ticket-delivery")
public class TicketDeliveryController {
  private final TicketDeliveryService service;

  public TicketDeliveryController(TicketDeliveryService service) {
    this.service = service;
  }

  @GetMapping("/api/bookings/{id}/receipt")
  public ResponseEntity<byte[]> receipt(@PathVariable UUID id, Principal principal)
      throws Exception {
    return service.receipt(id, principal);
  }

  @GetMapping("/api/bookings/{id}/pdf")
  public ResponseEntity<byte[]> pdf(@PathVariable UUID id, Principal principal) throws Exception {
    return service.pdf(id, principal);
  }

  @PostMapping("/api/bookings/{id}/email")
  public Map<?, ?> resend(@PathVariable UUID id, Principal principal) {
    return service.resend(id, principal);
  }

  @GetMapping("/api/bookings/{id}/email")
  public ResponseEntity<byte[]> preview(@PathVariable UUID id, Principal p) throws Exception {
    return service.preview(id, p);
  }
}
