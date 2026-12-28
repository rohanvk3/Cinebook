package com.cinebook.service;

import com.cinebook.config.MailSettings;
import com.cinebook.repository.TicketRepository;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingNotice {

  private final TicketRepository repository;
  private final MailSettings mail;

  public BookingNotice(TicketRepository repository, MailSettings mail) {
    this.repository = repository;
    this.mail = mail;
  }

  public void enqueue(UUID refund, String kind) {
    repository.queueNotice(refund, kind);
  }

  @Transactional
  @Scheduled(fixedDelay = 1800)
  public void send() {
    if (!mail.enabled()) return;
    var jobs = repository.nextNotice();
    if (jobs.isEmpty()) return;
    var job = jobs.get(0);
    String amount = "₹" + BigDecimal.valueOf((int) job.get("paise"), 2).toPlainString();
    String kind = (String) job.get("kind");
    String message =
        switch (kind) {
          case "CANCELLED" ->
              "Booking cancelled. Your seats were released. Check My bookings for your test"
                  + " refund.";
          case "SIMULATED" ->
              "Booking cancelled. Your seats were released and your demo refund was simulated.";
          case "PROCESSED" -> "Test refund processed. Reference " + job.get("provider_id");
          default ->
              "Your test refund needs attention. Please contact the theatre with your booking ID.";
        };
    var note = new SimpleMailMessage();
    note.setFrom(mail.from());
    note.setTo(mail.recipient((String) job.get("email")));
    note.setSubject("CineBook | " + message.split("[.]")[0]);
    note.setText(
        message
            + "\n\n"
            + Objects.toString(job.get("title"), "CineBook checkout")
            + "\nAmount "
            + amount
            + "\nBooking ID "
            + job.get("booking")
            + "\n\nTest transaction. No real funds moved.");
    try {
      mail.sender().send(note);
    } catch (RuntimeException e) {
      repository.retryNotice(((Number) job.get("id")).longValue());
      return;
    }
    repository.markSent(((Number) job.get("id")).longValue());
  }
}
