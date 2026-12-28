import test from "node:test";
import assert from "node:assert/strict";
import { configureTicketMail } from "./mail.mjs";

const settings = {
  BREVO_SMTP_LOGIN: "login@example.org",
  BREVO_SMTP_KEY: "test-only-key",
  CINEBOOK_MAIL_FROM: "tickets@example.org",
};

test("free hosting enables account delivery using authenticated STARTTLS, leaving Neon login alone", () => {
  const env = { ...settings, CINEBOOK_OTP_MODE: "disabled" };
  configureTicketMail(env);
  assert.equal(env.CINEBOOK_MAIL_MODE, "account");
  assert.equal(env.SPRING_MAIL_HOST, "smtp-relay.brevo.com");
  assert.equal(env.SPRING_MAIL_PORT, "2525");
  assert.equal(env.SPRING_MAIL_USERNAME, settings.BREVO_SMTP_LOGIN);
  assert.equal(env.SPRING_MAIL_PASSWORD, settings.BREVO_SMTP_KEY);
  assert.equal(env.CINEBOOK_MAIL_FROM, settings.CINEBOOK_MAIL_FROM);
  assert.equal(env.SMTP_AUTH, "true");
  assert.equal(env.SMTP_TLS, "true");
  assert.equal(env.CINEBOOK_OTP_MODE, "disabled");
  assert.equal(env.BREVO_SMTP_KEY, undefined);
});

test("missing, partial or invalid Brevo credentials do not enable delivery or expose secrets", (t) => {
  const warn = t.mock.method(console, "warn", () => {});
  for (const env of [
    {},
    { BREVO_SMTP_KEY: "sensitive" },
    { ...settings, CINEBOOK_MAIL_FROM: "bad\naddress@example.org" },
    { ...settings, BREVO_SMTP_KEY: "xkeysib-sensitive" },
  ]) {
    configureTicketMail(env);
    assert.equal(env.SPRING_MAIL_PASSWORD, undefined);
    assert.equal(env.CINEBOOK_MAIL_MODE, undefined);
  }
  assert.equal(warn.mock.callCount(), 3);
  assert.doesNotMatch(
    JSON.stringify(warn.mock.calls),
    /sensitive|test-only-key/,
  );
});

test("custom SMTP and explicit preview preferences are preserved", () => {
  const env = { SPRING_MAIL_HOST: "custom.example.org" };
  configureTicketMail(env);
  assert.deepEqual(env, { SPRING_MAIL_HOST: "custom.example.org" });
  const preview = { ...settings, CINEBOOK_MAIL_MODE: "preview" };
  configureTicketMail(preview);
  assert.equal(preview.CINEBOOK_MAIL_MODE, "preview");
});
