package com.cinebook.service;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import com.cinebook.dto.AvatarUpdate;
import com.cinebook.dto.LoginRequest;
import com.cinebook.dto.ProfileUpdate;
import com.cinebook.dto.RegistrationRequest;
import com.cinebook.repository.AccountRepository;
import com.cinebook.util.AvatarImage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.security.Principal;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {

  private final AccountRepository repository;
  private final SessionService sessions;
  private final BCryptPasswordEncoder encoder;

  AccountService(
      AccountRepository repository, SessionService sessions, BCryptPasswordEncoder encoder) {
    this.repository = repository;
    this.sessions = sessions;
    this.encoder = encoder;
  }

  public boolean google(String id) {
    return !id.equals("disabled");
  }

  public ResponseEntity<?> login(
      LoginRequest input, HttpServletRequest req, HttpServletResponse res) {
    return authenticate("login", input, req, res);
  }

  public ResponseEntity<?> admin(
      LoginRequest input, HttpServletRequest req, HttpServletResponse res) {
    return authenticate("admin-login", input, req, res);
  }

  public ResponseEntity<?> owner(
      LoginRequest input, HttpServletRequest req, HttpServletResponse res) {
    return authenticate("owner-login", input, req, res);
  }

  @Transactional
  public ResponseEntity<?> register(
      RegistrationRequest input, HttpServletRequest req, HttpServletResponse res) {
    return authenticate(
        "register",
        new LoginRequest(input.email(), input.password(), input.name(), input.code()),
        req,
        res);
  }

  private ResponseEntity<?> authenticate(
      String action, LoginRequest input, HttpServletRequest req, HttpServletResponse res) {
    String email = input.email().toLowerCase(Locale.ROOT);
    if (action.equals("register") && email.endsWith("@cine.test"))
      throw new ResponseStatusException(BAD_REQUEST, "Use a non-demo email address");
    if (input.password() != null
        && input.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw new ResponseStatusException(BAD_REQUEST, "Password too long");
    if (action.equals("register")) {
      if (input.name() == null || input.name().isBlank())
        throw new ResponseStatusException(BAD_REQUEST, "Enter a name");
      if (input.code() == null)
        throw new ResponseStatusException(BAD_REQUEST, "Request a verification code first.");
      var hashes = repository.attemptSignup(email);
      // Commit the increment even on mismatch. A concurrent registration can consume this code only
      // once.
      if (hashes.isEmpty() || !encoder.matches(input.code(), hashes.get(0)))
        return ResponseEntity.badRequest()
            .body(
                Map.of(
                    "message",
                    "Invalid or expired code. Check your email or request another code."));
      repository.consumeSignupCode(email);
      if (repository.register(
              email,
              input.name().strip(),
              input.password() == null ? null : encoder.encode(input.password()))
          == 0) throw new ResponseStatusException(CONFLICT, "Email already registered");
    }
    var users = repository.findCredentials(email);
    if (users.isEmpty()
        || (action.equals("admin-login") && !"ADMIN".equals(users.get(0).get("role")))
        || (action.equals("owner-login") && !"OWNER".equals(users.get(0).get("role")))
        || (!action.equals("register")
            && (users.get(0).get("password") == null
                || !encoder.matches(input.password(), (String) users.get(0).get("password")))))
      throw new ResponseStatusException(UNAUTHORIZED, "Check your email and password");
    return ResponseEntity.ok(sessions.create(users.get(0), req, res));
  }

  public Map<String, Object> me(Principal p) {
    return repository.profile(Integer.valueOf(p.getName()));
  }

  public Map<String, Object> edit(Principal p, ProfileUpdate input) {
    repository.changeName(input.name().strip(), Integer.valueOf(p.getName()));
    return me(p);
  }

  public Map<String, Object> changeAvatar(Principal p, AvatarUpdate input) {
    repository.changeAvatar(AvatarImage.normalize(input.avatar()), Integer.parseInt(p.getName()));
    return me(p);
  }
}
