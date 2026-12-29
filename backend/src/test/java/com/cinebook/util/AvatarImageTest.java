package com.cinebook.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class AvatarImageTest {
  private static final String JPEG = "data:image/jpeg;base64,";

  @Test
  void acceptsPresetsAndReset() {
    assertEquals("popcorn", AvatarImage.normalize("popcorn"));
    assertNull(AvatarImage.normalize(""));
  }

  @Test
  void acceptsOnlySmallSquareJpegsAndReencodesThem() throws IOException {
    var jpeg = photo(192);
    var normalized = AvatarImage.normalize(jpeg);
    var bytes = Base64.getDecoder().decode(normalized.substring(JPEG.length()));
    assertEquals(192, ImageIO.read(new ByteArrayInputStream(bytes)).getWidth());
    assertTrue(normalized.length() < 65536);
    assertThrows(ResponseStatusException.class, () -> AvatarImage.normalize(photo(193)));
  }

  @Test
  void rejectsArbitraryUrlsUnsupportedFormatsAndCorruptImages() {
    for (String invalid :
        new String[] {
          "https://example.org/x", "data:image/svg+xml,<svg/>", JPEG + "bad!", JPEG + "AA=="
        }) {
      assertThrows(ResponseStatusException.class, () -> AvatarImage.normalize(invalid));
    }
  }

  private String photo(int size) throws IOException {
    var out = new ByteArrayOutputStream();
    ImageIO.write(new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB), "jpg", out);
    return JPEG + Base64.getEncoder().encodeToString(out.toByteArray());
  }
}
