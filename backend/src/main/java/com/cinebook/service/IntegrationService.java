package com.cinebook.service;

import com.cinebook.config.MailSettings;
import com.cinebook.integration.RazorpayClient;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class IntegrationService {

  private final RazorpayClient razorpay;
  private final MailSettings mail;
  private final String codes;
  private final boolean managed;
  private final TmdbService tmdb;

  IntegrationService(
      RazorpayClient gateway,
      MailSettings mail,
      TmdbService tmdb,
      @Value("${CINEBOOK_NEON_AUTH_URL:}") String managedUrl,
      @Value("${cinebook.otp-mode}") String codes) {
    this.razorpay = gateway;
    this.mail = mail;
    this.codes = codes;
    this.tmdb = tmdb;
    this.managed = !managedUrl.isBlank();
  }

  public Map<String, Object> status() {
    return Map.of(
        "gateway",
        razorpay.enabled(),
        "tickets",
        mail.route(),
        "mail",
        mail.enabled(),
        "codes",
        managed ? "managed" : codes);
  }

  public Map<String, String> check() {
    String payment =
        razorpay.enabled()
            ? razorpay.check() ? "Connected" : "Check test keys or network"
            : "Demo checkout";
    String smtp =
        mail.enabled() || "smtp".equals(codes)
            ? mail.check() ? "Connected" : "Check SMTP login, host and TLS"
            : "Not configured";
    return Map.of("payment", payment, "smtp", smtp, "tmdb", tmdb.checkConnection());
  }
}
