package com.cinebook.service;

import com.cinebook.config.MailSettings;
import com.cinebook.dto.Receipt;
import com.cinebook.entity.MenuItem;
import com.cinebook.repository.TicketRepository;
import com.cinebook.util.TicketPdf;
import com.cinebook.util.TicketTemplate;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.io.ByteArrayOutputStream;
import java.security.Principal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TicketDeliveryService {

  private final BookingService bookings;
  private final TicketRepository repository;
  private final MailSettings mail;

  TicketDeliveryService(BookingService bookings, TicketRepository repository, MailSettings mail) {
    this.bookings = bookings;
    this.repository = repository;
    this.mail = mail;
  }

  static byte[] png(UUID id) throws Exception {
    var matrix = new MultiFormatWriter().encode(id.toString(), BarcodeFormat.QR_CODE, 320, 320);
    var out = new ByteArrayOutputStream();
    MatrixToImageWriter.writeToStream(matrix, "PNG", out);
    return out.toByteArray();
  }

  private Map<String, Object> activeTicket(UUID id, int user) {
    var t = bookings.ticket(id, user);
    if (t.get("confirmed") == null || t.get("cancelled") != null)
      throw new ResponseStatusException(HttpStatus.CONFLICT, "A confirmed ticket is required");
    return t;
  }

  public ResponseEntity<byte[]> receipt(UUID id, Principal principal) throws Exception {
    var t = activeTicket(id, Integer.parseInt(principal.getName()));
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_PDF)
        .cacheControl(CacheControl.noStore())
        .header("Content-Disposition", "attachment; filename=CineBook-receipt-" + id + ".pdf")
        .body(TicketPdf.receipt(t));
  }

  public ResponseEntity<byte[]> pdf(UUID id, Principal principal) throws Exception {
    var t = activeTicket(id, Integer.parseInt(principal.getName()));
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_PDF)
        .cacheControl(CacheControl.noStore())
        .header("Content-Disposition", "attachment; filename=CineBook-" + id + ".pdf")
        .body(TicketPdf.render(t, png(id)));
  }

  MimeMessage compose(UUID id, int user) throws Exception {
    var t = activeTicket(id, user);
    MimeMessage message =
        mail.sender() == null
            ? new MimeMessage(Session.getInstance(new Properties()))
            : mail.sender().createMimeMessage();
    var helper = new MimeMessageHelper(message, true, "UTF-8");
    helper.setFrom(mail.from());
    String owner = repository.customerEmail(user);
    helper.setTo(mail.recipient(owner));
    helper.setSubject("CineBook | Booking confirmed | " + id.toString().substring(0, 8));
    var date =
        ((java.sql.Timestamp) t.get("starts"))
            .toInstant()
            .atZone(ZoneId.of("Asia/Kolkata"))
            .format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy h:mm a", Locale.ENGLISH));
    var gst = (Receipt) t.get("gst");
    StringBuilder food = new StringBuilder();
    var cart = MenuItem.cart(t);
    for (var item : MenuItem.items)
      if (cart.getOrDefault(item.id(), 0) > 0)
        food.append(item.name() + " × " + cart.get(item.id()) + "\n");
    String tax = java.math.BigDecimal.valueOf(gst.cgst() + gst.sgst(), 2).toPlainString();
    helper.setText(
        "CineBook · Demo ticket\n\n"
            + t.get("title")
            + " • "
            + t.get("format")
            + "\n"
            + date
            + " IST\n"
            + t.get("name")
            + ", "
            + t.get("city")
            + "\nScreen "
            + t.get("screen")
            + " · Seats "
            + t.get("seats")
            + "\n\n"
            + food
            + "Total ₹"
            + t.get("total")
            + " including GST ₹"
            + tax
            + "\n\nBooking ID "
            + id
            + "\nShow the attached QR code at entry. No actual charge was made.",
        TicketTemplate.html(t, date, food.toString(), tax));
    byte[] qr = png(id);
    helper.addAttachment("CineBook-QR.png", new ByteArrayResource(qr), "image/png");
    helper.addAttachment(
        "CineBook-ticket.pdf", new ByteArrayResource(TicketPdf.render(t, qr)), "application/pdf");
    message.saveChanges();
    return message;
  }

  // One sender holds only the ticket row. Cancellation and a concurrent resend cannot race it.
  @Scheduled(fixedDelay = 1500)
  @Transactional
  public void deliverNext() {
    if (!mail.enabled()) return;
    var rows = repository.nextTicket();
    if (rows.isEmpty()) return;
    var job = rows.get(0);
    UUID id = job.id();
    String result;
    try {
      mail.sender().send(compose(id, job.customer()));
      result = "Submitted to SMTP";
    } catch (Exception e) {
      result = "Delivery failed";
    }
    repository.markDelivery(result, id);
  }

  @Transactional
  public Map<?, ?> resend(UUID id, Principal principal) {
    int user = Integer.parseInt(principal.getName());
    if (!mail.enabled())
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE, "Ticket email is not configured.");
    if (repository.resend(id, user) == 0)
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Use a confirmed ticket and wait 60 seconds between sends. Up to three resends are"
              + " allowed.");
    return bookings.ticket(id, user);
  }

  public ResponseEntity<byte[]> preview(UUID id, Principal p) throws Exception {
    var out = new ByteArrayOutputStream();
    compose(id, Integer.parseInt(p.getName())).writeTo(out);
    return ResponseEntity.ok()
        .header("Content-Disposition", "attachment; filename=CineBook.eml")
        .contentType(MediaType.parseMediaType("message/rfc822"))
        .body(out.toByteArray());
  }
}
