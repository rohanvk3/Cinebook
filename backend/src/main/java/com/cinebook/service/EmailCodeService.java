package com.cinebook.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;
import static org.springframework.http.HttpStatus.TOO_MANY_REQUESTS;

import com.cinebook.dto.CodePurpose;
import com.cinebook.dto.EmailCodeAttempt;
import com.cinebook.dto.EmailCodeRequest;
import com.cinebook.repository.EmailCodeRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmailCodeService {

  private final SecureRandom random = new SecureRandom();
  private final EmailCodeRepository repository;
  private final SessionService sessions;
  private final BCryptPasswordEncoder encoder;
  private final JavaMailSender mail;
  private final String mode, from;
  private final int hourlyLimit;
  private final Path inbox;

  EmailCodeService(
      EmailCodeRepository repository,
      SessionService sessions,
      BCryptPasswordEncoder encoder,
      ObjectProvider<JavaMailSender> mail,
      @Value("${cinebook.otp-mode}") String mode,
      @Value("${cinebook.otp-hourly-limit:30}") int hourlyLimit,
      @Value("${CINEBOOK_MAIL_FROM:tickets@cine.test}") String from,
      @Value("${CINEBOOK_OTP_DIR:${user.home}/.cinebook/otp}") String folder) {
    this.repository = repository;
    this.sessions = sessions;
    this.encoder = encoder;
    this.mail = mail.getIfAvailable();
    this.mode = mode;
    this.hourlyLimit = hourlyLimit;
    this.from = from;
    inbox = Path.of(folder);
  }

  public boolean enabled() {
    return "local".equals(mode) || ("smtp".equals(mode) && mail != null);
  }

  @Transactional
  public Map<String, String> request(EmailCodeRequest r, HttpServletRequest http) {
    boolean local = "local".equals(mode);
    if (!local && (!"smtp".equals(mode) || mail == null))
      throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Email sign-in is unavailable");
    if (repository.countRequest(http.getRemoteAddr(), hourlyLimit) == 0)
      throw new ResponseStatusException(
          TOO_MANY_REQUESTS, "Email request limit reached. Please try later.");
    String email = r.email().toLowerCase(Locale.ROOT);
    if (r.purpose() == CodePurpose.REGISTER && email.endsWith("@cine.test"))
      throw new ResponseStatusException(BAD_REQUEST, "Use a non-demo email address");
    String code = String.format(Locale.ROOT, "%06d", random.nextInt(1000000));
    // One challenge per account and purpose. Re-sends during cooldown leave the old code valid.
    String digest = encoder.encode(code);
    int issued =
        r.purpose() == CodePurpose.REGISTER
            ? repository.saveSignupCode(email, digest)
            : repository.saveAccountCode(
                r.purpose().name(), digest, email, r.purpose() == CodePurpose.LOGIN);
    if (issued == 1) deliver(local, email, r.purpose(), code);
    return Map.of("mode", mode);
  }

  private void deliver(boolean local, String email, CodePurpose purpose, String code) {
    String subject =
        purpose == CodePurpose.REGISTER
            ? "Verify your email"
            : purpose == CodePurpose.LOGIN ? "Sign in" : "Reset your password";
    String body =
        "Your CineBook code is " + code + ". It expires in 10 minutes. Do not share this code.";
    try {
      if (local) {
        Files.createDirectories(inbox);
        try (var files = Files.newDirectoryStream(inbox, "cinebook-*.eml")) {
          for (Path p : files)
            if (Files.getLastModifiedTime(p).toMillis() < System.currentTimeMillis() - 600000)
              Files.deleteIfExists(p);
        }
        Files.writeString(
            inbox.resolve("cinebook-" + UUID.randomUUID() + ".eml"),
            "To: " + email + "\r\nSubject: CineBook | " + subject + "\r\n\r\n" + body + "\r\n",
            StandardOpenOption.CREATE_NEW);
      } else {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(email);
        msg.setSubject("CineBook | " + subject);
        msg.setText(body);
        mail.send(msg);
      }
    } catch (Exception e) {
      throw new ResponseStatusException(
          SERVICE_UNAVAILABLE, "Could not deliver email. Check mail settings.");
    }
  }

  @Transactional
  public ResponseEntity<?> verify(
      EmailCodeAttempt a, HttpServletRequest req, HttpServletResponse res) {
    if (a.purpose() == CodePurpose.REGISTER)
      throw new ResponseStatusException(BAD_REQUEST, "Enter this code on the registration form.");
    boolean reset = a.purpose() == CodePurpose.RESET;
    if (reset
        && (a.password() == null
            || a.password().isBlank()
            || a.password().length() < 8
            || a.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72))
      throw new ResponseStatusException(BAD_REQUEST, "Use 8 or more characters, up to 72 bytes.");
    var rows = repository.findAccount(a.email().toLowerCase(Locale.ROOT), !reset);
    var invalid =
        ResponseEntity.badRequest()
            .body(
                Map.of("message", "Invalid or expired code. Request a new code after 60 seconds."));
    if (rows.isEmpty()) return invalid;
    var user = rows.get(0);
    int id = (int) user.get("id");
    var digests = repository.attemptCode(id, a.purpose().name());
    // Return a response on mismatch so the failed attempt is committed.
    if (digests.isEmpty() || !encoder.matches(a.code(), digests.get(0))) return invalid;
    repository.verifyEmail(id);
    req.setAttribute("actor", id);
    if (reset) {
      repository.resetPassword(encoder.encode(a.password()), id);
      repository.clearCodes(id);
      repository.revokeSessions(id);
      return ResponseEntity.ok(Map.of("reset", true));
    }
    repository.consumeLoginCode(id);
    return ResponseEntity.ok(sessions.create(user, req, res));
  }
}
