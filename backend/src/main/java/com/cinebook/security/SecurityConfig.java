package com.cinebook.security;

import static org.springframework.security.config.Customizer.withDefaults;

import com.cinebook.repository.SessionRepository;
import com.cinebook.service.ApiTraffic;
import com.cinebook.service.SessionService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;

@Configuration
public class SecurityConfig {

  private final String uiOrigin;
  private final SecretKeySpec key;

  SecurityConfig(
      @Value("${cinebook.ui-origin}") String origin,
      @Value("${cinebook.signing-key}") String secret) {
    uiOrigin = origin;
    byte[] bytes;
    if (secret.isBlank()) {
      bytes = new byte[32];
      new SecureRandom().nextBytes(bytes);
    } else {
      bytes = Base64.getDecoder().decode(secret);
      if (bytes.length != 32)
        throw new IllegalStateException("Expected a 32-byte Base64 signing key.");
    }
    key = new SecretKeySpec(bytes, "HmacSHA256");
  }

  @Bean
  JwtDecoder decoder(SessionRepository repository) {
    var decoder = NimbusJwtDecoder.withSecretKey(key).build();
    return token -> {
      var jwt = decoder.decode(token);
      Number version = jwt.getClaim("ver");
      if (version == null
          || jwt.getClaimAsString("sid") == null
          || jwt.getExpiresAt() == null
          || !jwt.getExpiresAt().isAfter(Instant.now())
          || !Boolean.TRUE.equals(
              repository.isActive(
                  Integer.parseInt(jwt.getSubject()),
                  version.intValue(),
                  UUID.fromString(jwt.getClaimAsString("sid")))))
        throw new BadJwtException("Session expired");
      return jwt;
    };
  }

  public String issue(Map<String, Object> user, UUID sid) {
    Instant now = Instant.now();
    var claims =
        JwtClaimsSet.builder()
            .subject(user.get("id").toString())
            .issuedAt(now)
            .expiresAt(now.plusSeconds(900))
            .id(UUID.randomUUID().toString())
            .claim("sid", sid.toString())
            .claim("ver", user.get("token_version"))
            .claim("scope", user.get("role"))
            .build();
    return new NimbusJwtEncoder(new ImmutableSecret<>(key))
        .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
        .getTokenValue();
  }

  @Bean
  @Order(1)
  SecurityFilterChain api(HttpSecurity http, ApiTraffic traffic) throws Exception {
    var cors = new CorsConfiguration();
    cors.setAllowedOrigins(List.of(uiOrigin));
    cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    cors.setAllowCredentials(true);
    cors.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-CineBook-Session"));
    cors.setExposedHeaders(List.of("X-Request-Id", "Retry-After", "X-RateLimit-Remaining"));
    return http.securityMatcher("/api/**")
        .addFilterBefore(new TrafficFilter(traffic), BearerTokenAuthenticationFilter.class)
        .cors(c -> c.configurationSource(req -> cors))
        .csrf(c -> c.disable())
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            a ->
                a.requestMatchers("/api/public/**")
                    .permitAll()
                    .requestMatchers(
                        "/api/admin/analytics",
                        "/api/admin/shows",
                        "/api/admin/shows/*",
                        "/api/admin/layouts/*/*",
                        "/api/admin/stock/*",
                        "/api/admin/stock/*/*",
                        "/api/admin/tickets/*",
                        "/api/admin/tickets/*/admit")
                    .hasAnyAuthority("SCOPE_ADMIN", "SCOPE_OWNER")
                    .requestMatchers("/api/admin/**")
                    .hasAuthority("SCOPE_ADMIN")
                    .anyRequest()
                    .authenticated())
        .oauth2ResourceServer(o -> o.jwt(withDefaults()))
        .build();
  }

  @Bean
  SecurityFilterChain google(
      HttpSecurity http, SessionRepository repository, SessionService sessions) throws Exception {
    return http.authorizeHttpRequests(a -> a.anyRequest().permitAll())
        .oauth2Login(
            o ->
                o.failureUrl(uiOrigin + "/#failed")
                    .successHandler(
                        (req, res, auth) -> {
                          OidcUser google = (OidcUser) auth.getPrincipal();
                          req.getSession().invalidate();
                          if (!Boolean.TRUE.equals(google.getEmailVerified())) {
                            res.sendRedirect(uiOrigin + "/#failed");
                            return;
                          }
                          repository.createGoogleAccount(
                              google.getEmail().toLowerCase(Locale.ROOT),
                              google.getFullName() == null ? "Viewer" : google.getFullName(),
                              google.getSubject());
                          var rows = repository.findGoogleAccount(google.getSubject());
                          res.sendRedirect(
                              uiOrigin
                                  + (rows.isEmpty()
                                      ? "/#failed"
                                      : "/#session="
                                          + sessions.create(rows.get(0), req, res).get("session")));
                        }))
        .build();
  }
}
