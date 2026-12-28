// Configure only ticket and refund delivery. Neon manages sign-in separately.
export function configureTicketMail(env) {
  const login = env.BREVO_SMTP_LOGIN?.trim();
  const key = env.BREVO_SMTP_KEY?.trim();
  const from = env.CINEBOOK_MAIL_FROM?.trim();
  if (!login && !key) return;
  const email = /^[^@\s<>;,]+@[^@\s<>;,]+\.[^@\s<>;,]+$/;
  if (
    !email.test(login ?? "") ||
    !email.test(from ?? "") ||
    !key ||
    /\s/.test(key) ||
    key.startsWith("xkeysib-")
  ) {
    console.warn(
      "Ticket mail setup incomplete. Check BREVO_SMTP_LOGIN, BREVO_SMTP_KEY and CINEBOOK_MAIL_FROM.",
    );
    return;
  }
  Object.assign(env, {
    SPRING_MAIL_HOST: "smtp-relay.brevo.com",
    SPRING_MAIL_PORT: "2525",
    SPRING_MAIL_USERNAME: login,
    SPRING_MAIL_PASSWORD: key,
    SMTP_AUTH: "true",
    SMTP_TLS: "true",
    CINEBOOK_MAIL_FROM: from,
    CINEBOOK_MAIL_MODE: env.CINEBOOK_MAIL_MODE || "account",
  });
  delete env.BREVO_SMTP_KEY;
  delete env.BREVO_SMTP_LOGIN;
}
