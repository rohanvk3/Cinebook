package com.cinebook.util;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.springframework.web.server.ResponseStatusException;

public final class AvatarImage {
  private static final Set<String> PRESETS =
      Set.of(
          "popcorn", "film", "planet", "ghost", "headphones", "camera",
          "spider-man", "batman", "iron-man", "krrish", "baahubali", "pushpa",
          "hermione", "wonder-woman", "jack-sparrow",
          "sherlock", "dracula", "king-kong", "alice", "cheshire-cat", "mad-hatter",
          "hanuman", "robin-hood", "cleopatra");
  private static final String PREFIX = "data:image/jpeg;base64,";
  private static final int SIDE = 192;

  private AvatarImage() {}

  public static String normalize(String avatar) {
    if (avatar.isEmpty()) return null;
    if (PRESETS.contains(avatar)) return avatar;
    if (!avatar.startsWith(PREFIX) || avatar.length() > 65536) throw invalid();

    // Check dimensions before decoding, then discard metadata and any trailing bytes.
    var reader = ImageIO.getImageReadersByFormatName("JPEG").next();
    try {
      byte[] bytes = Base64.getDecoder().decode(avatar.substring(PREFIX.length()));
      try (var stream = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
        reader.setInput(stream, true, true);
        if (reader.getWidth(0) != SIDE || reader.getHeight(0) != SIDE) throw invalid();
        var rgb = new BufferedImage(SIDE, SIDE, BufferedImage.TYPE_INT_RGB);
        var graphics = rgb.createGraphics();
        try {
          graphics.drawImage(reader.read(0), 0, 0, null);
        } finally {
          graphics.dispose();
        }
        var output = new ByteArrayOutputStream();
        ImageIO.write(rgb, "jpeg", output);
        return PREFIX + Base64.getEncoder().encodeToString(output.toByteArray());
      }
    } catch (IOException | IllegalArgumentException e) {
      throw invalid();
    } finally {
      reader.dispose();
    }
  }

  private static ResponseStatusException invalid() {
    return new ResponseStatusException(BAD_REQUEST, "Choose a valid avatar or upload a new photo.");
  }
}
