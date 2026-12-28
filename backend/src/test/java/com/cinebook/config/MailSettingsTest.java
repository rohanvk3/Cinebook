package com.cinebook.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

class MailSettingsTest {

  private MailSettings settings(String mode, String override) {
    var factory = new StaticListableBeanFactory();
    factory.addBean("mail", new JavaMailSenderImpl());
    return new MailSettings(
        factory.getBeanProvider(JavaMailSender.class),
        "sender@example.org",
        override,
        "operator@example.org",
        mode);
  }

  @Test
  void accountModeDeliversToTheOwner() {
    MailSettings mail = settings("account", "");
    assertTrue(mail.enabled());
    assertEquals("customer@example.org", mail.recipient("customer@example.org"));
    assertEquals("operator@example.org", mail.recipient("rohan@cine.test"));
    assertEquals("operator@example.org", mail.recipient("admin@cine.test"));
  }

  @Test
  void previewAndFixedTestInbox() {
    assertFalse(settings("preview", "").enabled());
    assertEquals(
        "catcher@example.org",
        settings("preview", "catcher@example.org").recipient("customer@example.org"));
  }
}
