package com.cinebook.util;

import com.cinebook.dto.Receipt;
import com.cinebook.entity.MenuItem;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

public final class TicketPdf {

  private static final Color INK = new Color(0x181A2D),
      RED = new Color(0xE5254D),
      MUTED = new Color(0x596076);
  private final PDPageContentStream canvas;
  private final PDType0Font normal, bold;

  private TicketPdf(PDDocument doc, PDPageContentStream canvas) throws IOException {
    this.canvas = canvas;
    normal = load(doc, "DejaVuSans");
    bold = load(doc, "DejaVuSans-Bold");
  }

  private static PDType0Font load(PDDocument doc, String file) throws IOException {
    try (var input = TicketPdf.class.getResourceAsStream("/fonts/" + file + ".ttf")) {
      return PDType0Font.load(doc, input);
    }
  }

  private void box(Color c, float x, float y, float w, float h) throws IOException {
    canvas.setNonStrokingColor(c);
    canvas.addRect(x, y, w, h);
    canvas.fill();
  }

  private void text(String value, int x, int y, int size, int max, Color color, boolean strong)
      throws IOException {
    var font = strong ? bold : normal;
    StringBuilder clean = new StringBuilder();
    for (int cp : value.codePoints().toArray()) {
      String letter = Character.toString(cp);
      try {
        font.encode(letter);
        clean.append(letter);
      } catch (IllegalArgumentException e) {
        clean.append('?');
      }
    }
    String line = clean.toString();
    float width = font.getStringWidth(line) / 1000;
    float fit = Math.max(Math.min(10, size), Math.min(size, max / Math.max(1, width)));
    if (width * fit > max) {
      int end = line.length();
      while (end > 0 && (font.getStringWidth(line.substring(0, end) + "…") * fit) / 1000 > max)
        end = line.offsetByCodePoints(end, -1);
      line = line.substring(0, end) + "…";
    }
    canvas.beginText();
    canvas.setNonStrokingColor(color);
    canvas.setFont(font, fit);
    canvas.newLineAtOffset(x, y);
    canvas.showText(line);
    canvas.endText();
  }

  public static byte[] render(Map<String, Object> t, byte[] qr) throws IOException {
    try (var doc = new PDDocument();
        var bytes = new ByteArrayOutputStream()) {
      var page = new PDPage(new PDRectangle(460, 632));
      doc.addPage(page);
      doc.getDocumentInformation().setTitle("CineBook • " + t.get("title"));
      try (var stream = new PDPageContentStream(doc, page)) {
        var pageArt = new TicketPdf(doc, stream);
        pageArt.draw(t);
        stream.drawImage(PDImageXObject.createFromByteArray(doc, qr, "Code"), 290, 42, 146, 146);
      }
      doc.save(bytes);
      return bytes.toByteArray();
    }
  }

  public static byte[] receipt(Map<String, Object> t) throws IOException {
    try (var doc = new PDDocument();
        var out = new ByteArrayOutputStream()) {
      var page = new PDPage(new PDRectangle(460, 632));
      doc.addPage(page);
      try (var stream = new PDPageContentStream(doc, page)) {
        new TicketPdf(doc, stream).drawReceipt(t);
      }
      doc.save(out);
      return out.toByteArray();
    }
  }

  private static String inr(long paise) {
    return "₹" + BigDecimal.valueOf(paise, 2).toPlainString();
  }

  private void drawReceipt(Map<String, Object> t) throws IOException {
    var bill = Receipt.of(t);
    box(INK, 0, 567, 460, 65);
    box(RED, 0, 562, 460, 5);
    text("CineBook", 26, 588, 23, 210, Color.WHITE, true);
    text("GST BREAKDOWN", 300, 591, 11, 135, Color.WHITE, true);
    text(t.get("title").toString(), 26, 520, 23, 405, INK, true);
    text(
        t.get("name") + " • " + t.get("city") + " • Screen " + t.get("screen"),
        26,
        495,
        12,
        405,
        INK,
        true);
    var date =
        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
            .withZone(ZoneId.of("Asia/Kolkata"));
    text(
        "Booked " + date.format(((java.sql.Timestamp) t.get("confirmed")).toInstant()) + " IST",
        26,
        474,
        11,
        405,
        MUTED,
        false);
    text("Booking " + t.get("id"), 26, 455, 11, 405, MUTED, false);
    box(new Color(0xF5F5FA), 22, 400, 416, 34);
    String[] labels = {"Description", "Taxable", "GST", "Incl. GST"};
    int[] pos = {30, 200, 280, 353};
    for (int i = 0; i < 4; i++) text(labels[i], pos[i], 413, 10, 82, MUTED, true);
    int y = 377;
    for (var line : bill.lines()) {
      text(line.label() + " • " + line.rate() + "%", 30, y, 11, 164, INK, true);
      text(inr(line.gross() - line.tax()), 200, y, 11, 76, INK, false);
      text(inr(line.tax()), 280, y, 11, 69, INK, false);
      text(inr(line.gross()), 353, y, 11, 80, INK, true);
      y -= 27;
    }
    String offer =
        (int) t.get("discount") > 0
            ? "After " + t.get("offer_code") + " discount of ₹" + t.get("discount")
            : "No discount applied";
    text(offer, 26, 255, 11, 400, MUTED, false);
    text("Taxable value", 26, 216, 12, 230, INK, true);
    text(inr(bill.taxable()), 325, 216, 12, 105, INK, true);
    text("CGST", 26, 193, 12, 200, MUTED, false);
    text(inr(bill.cgst()), 325, 193, 12, 105, INK, false);
    text("SGST", 26, 170, 12, 200, MUTED, false);
    text(inr(bill.sgst()), 325, 170, 12, 105, INK, false);
    box(INK, 26, 150, 408, 1);
    text("Total paid", 26, 115, 18, 230, INK, true);
    text(inr(bill.taxable() + bill.cgst() + bill.sgst()), 302, 115, 18, 130, INK, true);
    text("DEMO RECEIPT • FOR INTERVIEW USE ONLY", 26, 64, 11, 404, RED, true);
    text(
        "Illustrative local GST calculation. Invalid for tax claims.",
        26,
        43,
        10,
        405,
        MUTED,
        false);
  }

  private void draw(Map<String, Object> t) throws IOException {
    box(INK, 0, 567, 460, 65);
    box(RED, 0, 562, 460, 5);
    text("CineBook", 26, 588, 23, 210, Color.WHITE, true);
    text("ADMISSION   /   DEMO", 290, 591, 11, 145, Color.WHITE, true);
    text(t.get("title").toString(), 26, 517, 26, 405, INK, true);
    text(
        t.get("language") + "   •   " + t.get("format") + "   •   " + t.get("certificate"),
        26,
        493,
        12,
        405,
        MUTED,
        false);
    var time = ((java.sql.Timestamp) t.get("starts")).toInstant().atZone(ZoneId.of("Asia/Kolkata"));
    text(
        time.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy   •   h:mm a", Locale.ENGLISH))
            + " IST",
        26,
        454,
        16,
        405,
        INK,
        true);
    text(t.get("name") + ", " + t.get("city"), 26, 430, 14, 405, INK, true);
    text(Objects.toString(t.get("address"), ""), 26, 411, 11, 405, MUTED, false);
    box(new Color(0xFFF0F2), 24, 322, 412, 66);
    text("SCREEN", 37, 365, 10, 70, RED, true);
    text("SEATS", 129, 365, 10, 100, RED, true);
    text(t.get("screen").toString(), 37, 339, 18, 70, INK, true);
    text(t.get("seats").toString(), 129, 339, 17, 294, INK, true);
    var food = MenuItem.cart(t);
    var snacks =
        MenuItem.items.stream()
            .filter(x -> food.getOrDefault(x.id(), 0) > 0)
            .map(x -> x.name() + " × " + food.get(x.id()))
            .toList();
    text("COUNTER PICKUP", 26, 294, 10, 200, MUTED, true);
    if (snacks.isEmpty()) text("No food or drinks added", 26, 270, 11, 400, INK, false);
    for (int i = 0; i < snacks.size(); i += 3)
      text(
          String.join("   •   ", snacks.subList(i, Math.min(i + 3, snacks.size()))),
          26,
          270 - (i / 3) * 17,
          11,
          408,
          INK,
          false);
    for (int x = 0; x < 460; x += 10) box(new Color(0xCFD1DD), x, 206, 6, 1);
    var tax = (Receipt) t.get("gst");
    text("TOTAL PAID", 26, 165, 10, 240, MUTED, true);
    text("₹" + t.get("total"), 26, 134, 23, 240, INK, true);
    text(
        "Includes ₹" + BigDecimal.valueOf(tax.cgst() + tax.sgst(), 2) + " GST",
        26,
        113,
        11,
        245,
        MUTED,
        false);
    text("BOOKING ID", 26, 79, 10, 240, MUTED, true);
    text(t.get("id").toString(), 26, 60, 10, 253, INK, false);
    text("Show this QR at entry. Cancelled tickets are invalid.", 26, 20, 10, 405, MUTED, false);
  }
}
