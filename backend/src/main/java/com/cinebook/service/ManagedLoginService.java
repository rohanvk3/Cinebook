package com.cinebook.service;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.cinebook.dto.SessionExchange;
import com.cinebook.repository.ManagedLoginRepository;
import com.cinebook.security.ManagedIdentity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ManagedLoginService {

  private final ManagedLoginRepository repository;
  private final SessionService sessions;
  private final ManagedIdentity provider;

  ManagedLoginService(
      ManagedLoginRepository repository,
      SessionService sessions,
      @Value("${CINEBOOK_NEON_AUTH_URL:}") String url)
      throws java.net.MalformedURLException {
    this.repository = repository;
    this.sessions = sessions;
    this.provider = url.isBlank() ? null : ManagedIdentity.connect(url);
  }

  public Map<String, String> options() {
    return Map.of("url", provider == null ? "" : provider.issuer());
  }

  @Transactional
  public Map<String, String> exchange(
      SessionExchange input, HttpServletRequest req, HttpServletResponse res) {
    if (provider == null)
      throw new ResponseStatusException(NOT_FOUND, "Managed sign-in is disabled.");
    var subject = provider.verify(input.assertion());
    // The SDK supplies only proof of identity. Email, active session and verification
    // are read from the same Neon branch. Roles always come from CineBook.
    var verified = repository.verifiedSession(subject, input.session());
    if (verified.size() != 1) throw ManagedIdentity.invalid("SESSION");
    var info = verified.get(0);
    String email = info.email();
    if (email == null || email.isBlank() || email.length() > 254 || email.endsWith("@cine.test"))
      throw ManagedIdentity.invalid("ACCOUNT");
    if (repository.claimSession(input.session(), info.expires()) != 1)
      throw ManagedIdentity.invalid("REPLAY");
    repository.register(email, info.name(), subject);
    var rows = repository.findAccount(subject, email);
    if (rows.isEmpty())
      throw new ResponseStatusException(
          CONFLICT, "That email already has an account. Use the original sign-in method.");
    return sessions.create(rows.get(0), req, res);
  }
}
