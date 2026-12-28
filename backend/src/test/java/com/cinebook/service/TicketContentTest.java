package com.cinebook.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cinebook.util.TicketTemplate;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import java.io.ByteArrayInputStream;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class TicketContentTest {

  @Test
  void attachmentScansToBookingId() throws Exception {
    // Use repeatable fixtures with distinct QR masks. The attachment is a raw barcode,
    // so the reader does not need a camera landmark search on a synthetic PNG.
    for (var value :
        new String[] {
          "00000000-0000-4000-8000-000000000000",
          "2fe11c71-9ef3-4641-97f4-71b11795b22d",
          "ffffffff-ffff-4fff-bfff-ffffffffffff",
        }) {
      var id = UUID.fromString(value);
      var image = ImageIO.read(new ByteArrayInputStream(TicketDeliveryService.png(id)));
      var source = new BufferedImageLuminanceSource(image);
      var bitmap = new BinaryBitmap(new HybridBinarizer(source));
      assertEquals(
          id.toString(),
          new MultiFormatReader()
              .decode(bitmap, Map.of(DecodeHintType.PURE_BARCODE, Boolean.TRUE))
              .getText());
    }
  }

  @Test
  void htmlEscapesCatalogueAndFoodNames() {
    var ticket =
        Map.<String, Object>of(
            "title",
            "Two <films> & one ticket",
            "name",
            "Screens <West>",
            "seats",
            "D4",
            "total",
            275);
    String message = TicketTemplate.html(ticket, "Sat 5 PM", "<Cola> × 1", "29.00");
    assertTrue(message.contains("Two &lt;films&gt; &amp; one ticket"));
    assertTrue(message.contains("Screens &lt;West&gt;"));
    assertTrue(message.contains("&lt;Cola&gt; × 1"));
    assertTrue(message.contains("₹275"));
  }
}
