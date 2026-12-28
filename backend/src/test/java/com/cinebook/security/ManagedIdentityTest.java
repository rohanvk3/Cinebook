package com.cinebook.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.Ed25519Signer;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.nimbusds.jose.jwk.gen.OctetKeyPairGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ManagedIdentityTest {

  private final String origin = "https://ep-example.neonauth.c-1.ap-southeast-1.aws.neon.tech";
  private final String issuer = origin + "/cinebook/auth";
  private final UUID user = UUID.randomUUID();
  private final OctetKeyPair key;
  private final ManagedIdentity verifier;

  ManagedIdentityTest() throws Exception {
    key = new OctetKeyPairGenerator(Curve.Ed25519).keyID("fixture").generate();
    verifier = new ManagedIdentity(issuer, new ImmutableJWKSet<>(new JWKSet(key.toPublicJWK())));
  }

  private String assertion(String iss, String aud, int ttl, String subject, OctetKeyPair signer)
      throws Exception {
    var now = Instant.now();
    var jwt =
        new SignedJWT(
            new JWSHeader.Builder(JWSAlgorithm.EdDSA).keyID("fixture").build(),
            new JWTClaimsSet.Builder()
                .subject(subject)
                .issuer(iss)
                .audience(aud)
                .issueTime(Date.from(now.minusSeconds(20)))
                .expirationTime(Date.from(now.plusSeconds(ttl)))
                .build());
    jwt.sign(new Ed25519Signer(signer));
    return jwt.serialize();
  }

  @Test
  void verifiesSignedSubject() throws Exception {
    assertEquals(user, verifier.verify(assertion(issuer, origin, 90, user.toString(), key)));
  }

  @Test
  void acceptsBetterAuthOriginWithDatabaseSigningKey() throws Exception {
    assertEquals(user, verifier.verify(assertion(origin, origin, 90, user.toString(), key)));
  }

  @Test
  void rejectsUntrustedProofs() throws Exception {
    var other = new OctetKeyPairGenerator(Curve.Ed25519).keyID("fixture").generate();
    for (String s :
        List.of(
            "garbage",
            assertion(origin + ".example.com", origin, 90, user.toString(), key),
            assertion(origin, "https://other.example", 90, user.toString(), key),
            assertion(origin, origin, 90, user.toString(), other),
            assertion(issuer, origin, 90, user.toString(), other),
            assertion(issuer + "/other", origin, 90, user.toString(), key),
            assertion(issuer, "https://other.example", 90, user.toString(), key),
            assertion(issuer, origin, -5, user.toString(), key),
            assertion(issuer, origin, 90, "anonymous", key))) {
      assertThrows(ResponseStatusException.class, () -> verifier.verify(s));
    }
  }

  @Test
  void rejectsUntrustedKeySource() {
    assertThrows(
        IllegalArgumentException.class, () -> ManagedIdentity.connect("https://example.org/auth"));
  }
}
