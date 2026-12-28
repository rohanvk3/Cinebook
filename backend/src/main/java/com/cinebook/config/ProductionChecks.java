package com.cinebook.config;

import com.cinebook.repository.DemoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
class ProductionChecks {

  ProductionChecks(
      DemoRepository repository,
      @Value("${cinebook.ui-origin}") String origin,
      @Value("${cinebook.signing-key}") String signingKey,
      @Value("${cinebook.otp-mode}") String mode,
      @Value("${spring.datasource.password}") String password,
      @Value("${spring.mail.host:}") String mailHost) {
    if (!origin.matches("https://[a-zA-Z0-9.-]+(:[0-9]{1,5})?")
        || signingKey.isBlank()
        || password.isBlank())
      throw new IllegalStateException("Check HTTPS origin, signing key and database password");
    if (!(mode.equals("disabled") || (mode.equals("smtp") && !mailHost.isBlank()))
        || System.getenv("CINEBOOK_MAIL_TO") != null)
      throw new IllegalStateException(
          "Local OTP files and test ticket forwarding are disabled for prod. Configure SMTP or"
              + " disable OTP.");
    if (Boolean.TRUE.equals(repository.hasLocalUsers()))
      throw new IllegalStateException("Use a dedicated database without demo accounts");
  }
}
