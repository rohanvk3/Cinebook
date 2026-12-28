package com.cinebook.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.Ed25519Verifier;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.JWKMatcher;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.KeyType;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.util.DefaultResourceRetriever;
import com.nimbusds.jwt.SignedJWT;
import java.net.URI;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Verify a short-lived provider assertion against this deployment's pinned issuer. */
public final class ManagedIdentity {

  private final String issuer;

  public String issuer() {
    return issuer;
  }

  private final String origin;
  private final JWKSource<SecurityContext> keys;

  public static ManagedIdentity connect(String url) throws java.net.MalformedURLException {
    String issuer = url.strip().replaceAll("/+$", "");
    if (!issuer.matches(
        "https://[a-z0-9-]+[.]neonauth[.][a-z0-9.-]+[.]neon[.]tech/[A-Za-z0-9_-]+/auth"))
      throw new IllegalArgumentException("Set CINEBOOK_NEON_AUTH_URL to the Neon branch Auth URL");
    return new ManagedIdentity(
        issuer,
        JWKSourceBuilder.<SecurityContext>create(
                URI.create(issuer + "/.well-known/jwks.json").toURL(),
                new DefaultResourceRetriever(4000, 5000, 65536))
            .build());
  }

  ManagedIdentity(String issuer, JWKSource<SecurityContext> keys) {
    this.issuer = issuer;
    this.origin = "https://" + URI.create(issuer).getHost();
    this.keys = keys;
  }

  public UUID verify(String assertion) {
    try {
      SignedJWT jwt = SignedJWT.parse(assertion);
      var header = jwt.getHeader();
      if (!JWSAlgorithm.EdDSA.equals(header.getAlgorithm()) || header.getKeyID() == null)
        throw invalid("HEADER");
      var selected =
          keys.get(
              new JWKSelector(
                  new JWKMatcher.Builder()
                      .keyID(header.getKeyID())
                      .keyType(KeyType.OKP)
                      .curve(Curve.Ed25519)
                      .build()),
              null);
      if (selected.size() != 1) throw invalid("KEY");
      if (!jwt.verify(new Ed25519Verifier(selected.get(0).toOctetKeyPair())))
        throw invalid("SIGNATURE");
      var claims = jwt.getJWTClaimsSet();
      Instant now = Instant.now();
      URI expected = URI.create(issuer);
      // Better Auth defaults to the origin for user tokens. Neon also
      // issues tokens with the complete database-specific auth URL.
      // Always use the configured database's JWKS, never a URL from a token.
      if (!matchesProvider(claims.getIssuer())) throw invalid("ISSUER");
      if (claims.getAudience().stream().noneMatch(this::matchesProvider)) throw invalid("AUDIENCE");
      Object endpoint = claims.getClaim("endpointId");
      Object database = claims.getClaim("database");
      if ((endpoint != null && !expected.getHost().split("[.]")[0].equals(endpoint))
          || (database != null && !expected.getPath().split("/")[1].equals(database)))
        throw invalid("BRANCH");
      if (claims.getExpirationTime() == null
          || !claims.getExpirationTime().toInstant().isAfter(now)) throw invalid("EXPIRY");
      if (claims.getIssueTime() == null
          || claims.getIssueTime().toInstant().isAfter(now.plusSeconds(30))
          || (claims.getNotBeforeTime() != null
              && claims.getNotBeforeTime().toInstant().isAfter(now))) throw invalid("TIME");
      if (claims.getSubject() == null) throw invalid("SUBJECT");
      try {
        return UUID.fromString(claims.getSubject());
      } catch (IllegalArgumentException malformed) {
        throw invalid("SUBJECT");
      }
    } catch (com.nimbusds.jose.KeySourceException unavailable) {
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE, "Login service is unavailable. Please retry.");
    } catch (java.text.ParseException
        | com.nimbusds.jose.JOSEException
        | IllegalArgumentException e) {
      throw invalid("FORMAT");
    }
  }

  private boolean matchesProvider(String value) {
    return origin.equals(value)
        || issuer.equals(value)
        || (origin + "/").equals(value)
        || (issuer + "/").equals(value);
  }

  public static ResponseStatusException invalid(String reason) {
    org.slf4j.LoggerFactory.getLogger(ManagedIdentity.class)
        .warn("cinebook.signin rejected reason={}", reason);
    return new ResponseStatusException(
        HttpStatus.UNAUTHORIZED,
        "Could not verify sign-in (" + reason + "). Please sign in again.");
  }
}
