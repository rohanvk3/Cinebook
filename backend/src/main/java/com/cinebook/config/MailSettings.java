package com.cinebook.config;

import java.util.Set;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;

@Component
public final class MailSettings {

  private final JavaMailSender sender;
  private final String from;
  private final String testInbox, demoInbox;
  private final boolean account;

  public MailSettings(
      ObjectProvider<JavaMailSender> provider,
      @Value("${CINEBOOK_MAIL_FROM:${spring.mail.username:tickets@cine.test}}") String from,
      @Value("${CINEBOOK_MAIL_TO:}") String testInbox,
      @Value("${CINEBOOK_DEMO_TO:}") String demoInbox,
      @Value("${CINEBOOK_MAIL_MODE:preview}") String mode) {
    sender = provider.getIfAvailable();
    this.from = from.strip();
    this.testInbox = testInbox.strip();
    this.demoInbox = demoInbox.strip();
    if (!Set.of("account", "preview").contains(mode))
      throw new IllegalStateException("Use account or preview for CINEBOOK_MAIL_MODE");
    account = "account".equals(mode);
    if ((account || !this.testInbox.isEmpty()) && sender == null)
      throw new IllegalStateException("Configure SPRING_MAIL_HOST to enable ticket emails");
  }

  public boolean enabled() {
    return sender != null && (account || !testInbox.isEmpty());
  }

  public String route() {
    return !enabled() ? "Preview only" : testInbox.isEmpty() ? "Account email" : "Fixed test inbox";
  }

  public String recipient(String owner) {
    if (!testInbox.isEmpty()) return testInbox;
    if (!demoInbox.isEmpty()
        && ("rohan@cine.test".equals(owner)
            || "admin@cine.test".equals(owner)
            || "owner@cine.test".equals(owner))) return demoInbox;
    return owner;
  }

  public boolean check() {
    if (!(sender instanceof JavaMailSenderImpl smtp)) return false;
    try {
      smtp.testConnection();
      return true;
    } catch (Exception problem) {
      return false;
    }
  }

  public JavaMailSender sender() {
    return sender;
  }

  public String from() {
    return from;
  }
}
