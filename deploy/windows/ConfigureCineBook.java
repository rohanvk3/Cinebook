import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.util.*;

/** Local setup for Java 17 source-file mode. Secrets never enter command-line history. */
class ConfigureCineBook {

  private static final Console console = System.console();
  private static final Properties props = new Properties();
  private static final Path folder = Path.of(
    System.getProperty("user.home"),
    ".cinebook"
  );
  private static final Path file = folder.resolve("integrations.properties");

  static String prompt(String question) {
    String answer = console.readLine("%s ", question);
    if (answer == null) throw new IllegalArgumentException("Setup cancelled.");
    return answer.strip();
  }

  static String secret(String question) {
    char[] value = console.readPassword("%s ", question);
    if (value == null) throw new IllegalArgumentException("Setup cancelled.");
    try {
      return new String(value).strip();
    } finally {
      Arrays.fill(value, ' ');
    }
  }

  static void save() throws IOException {
    Files.createDirectories(folder);
    Path tmp = Files.createTempFile(folder, "settings-", ".tmp");
    try {
      var acl = Files.getFileAttributeView(tmp, AclFileAttributeView.class);
      if (acl != null) {
        var rule = AclEntry.newBuilder()
          .setPrincipal(Files.getOwner(tmp))
          .setType(AclEntryType.ALLOW)
          .setPermissions(EnumSet.allOf(AclEntryPermission.class))
          .build();
        acl.setAcl(List.of(rule));
      } else Files.setPosixFilePermissions(
        tmp,
        PosixFilePermissions.fromString("rw-------")
      );
      try (var output = Files.newOutputStream(tmp)) {
        props.store(
          output,
          "CineBook local credentials. Never share this file."
        );
      }
      Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(tmp);
    }
  }

  static void configure() throws IOException {
    if (Files.exists(file)) try (var in = Files.newInputStream(file)) {
      props.load(in);
    }
    console.printf(
      "%nCineBook | Local setup%nYour private settings stay in %s.%nPress Enter to keep an existing setting. Secrets are hidden.%n%n",
      file
    );
    var key = prompt("Razorpay test Key ID (rzp_test_... or 'off'):");
    if (key.equalsIgnoreCase("off")) {
      props.remove("RAZORPAY_KEY_ID");
      props.remove("RAZORPAY_KEY_SECRET");
      props.remove("RAZORPAY_WEBHOOK_SECRET");
    } else if (!key.isEmpty()) {
      if (
        !key.matches("rzp_test_[A-Za-z0-9]+")
      ) throw new IllegalArgumentException(
        "Use the test Key ID, starting with rzp_test_."
      );
      var value = secret("Razorpay test Key Secret:");
      if (value.isBlank()) throw new IllegalArgumentException(
        "Enter the matching test Key Secret."
      );
      props.setProperty("RAZORPAY_KEY_ID", key);
      props.setProperty("RAZORPAY_KEY_SECRET", value);
    }
    var email = prompt(
      "Gmail sender address for ticket email and OTP (or 'off'):"
    );
    if (email.equalsIgnoreCase("off")) {
      for (String name : List.of(
        "spring.mail.host",
        "spring.mail.port",
        "spring.mail.username",
        "spring.mail.password",
        "CINEBOOK_MAIL_FROM",
        "CINEBOOK_MAIL_MODE",
        "CINEBOOK_DEMO_TO",
        "CINEBOOK_OTP_MODE"
      ))
        props.remove(name);
    } else if (!email.isEmpty()) {
      if (
        !email.matches("[^@\\s]+@[^@\\s]+[.][^@\\s]+")
      ) throw new IllegalArgumentException("Enter an email address.");
      String pass = secret(
        "Google 16-character App Password (not your Gmail password):"
      ).replace(" ", "");
      if (!pass.matches("[a-zA-Z0-9]{16}")) throw new IllegalArgumentException(
        "A Google App Password has 16 characters."
      );
      props.setProperty("spring.mail.host", "smtp.gmail.com");
      props.setProperty("spring.mail.port", "587");
      props.setProperty("spring.mail.username", email);
      props.setProperty("spring.mail.password", pass);
      props.setProperty("CINEBOOK_MAIL_FROM", email);
      props.setProperty("CINEBOOK_MAIL_MODE", "account");
      props.setProperty("CINEBOOK_DEMO_TO", email);
      props.setProperty("CINEBOOK_OTP_MODE", "smtp");
    }
    var movie = secret("Optional TMDB API Read Access Token (Enter to skip):");
    if (!movie.isEmpty()) props.setProperty(
      "TMDB_READ_TOKEN",
      movie.replaceFirst("(?i)^Bearer +", "")
    );
    if (props.containsKey("RAZORPAY_KEY_ID")) {
      var webhook = secret(
        "Optional Razorpay TEST webhook secret (Enter to skip, off to remove):"
      );
      if (webhook.equalsIgnoreCase("off")) props.remove(
        "RAZORPAY_WEBHOOK_SECRET"
      );
      else if (!webhook.isEmpty()) {
        if (
          webhook.equals(props.getProperty("RAZORPAY_KEY_SECRET"))
        ) throw new IllegalArgumentException(
          "Choose a separate webhook secret."
        );
        props.setProperty("RAZORPAY_WEBHOOK_SECRET", webhook);
      }
    }
    save();
    console.printf(
      "%nSaved. Restart CineBook and open Admin > Integrations > Check connections.%n"
    );
  }

  public static void main(String[] args) {
    if (console == null) {
      System.err.println("Run this setup in a terminal.");
      System.exit(1);
    }
    try {
      configure();
    } catch (Exception e) {
      System.err.println("Settings unchanged. " + e.getMessage());
      System.exit(1);
    }
  }
}
