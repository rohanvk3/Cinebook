# Render deployment

The [Render Blueprint](../../render.yaml) builds the Next.js static export and packages it with Spring Boot. One service handles both the UI and API. The build and start commands run from the repository root.

1. Create a dedicated PostgreSQL database. For Neon, use a direct connection with pooling off.
2. Connect the repository to a Render Blueprint. Set `DATABASE_URL` privately in Render. The Blueprint generates `CINEBOOK_SIGNING_KEY`. Keep this key stable across releases.
3. Configure sign-in before sharing the demo. For Neon Auth, enable Google or email codes on the same database branch, add the public HTTPS origin to trusted origins and set `CINEBOOK_NEON_AUTH_URL` to the branch Auth URL ending in `/auth`.
4. Deploy and check `/healthz`. The Blueprint uses manual deployments. For subsequent changes, choose **Manual Deploy → Deploy latest commit**.

## Optional settings

| Feature | Service environment variables |
| --- | --- |
| Rolling demo showtimes | `CINEBOOK_SAMPLE_CATALOGUE=true` on a dedicated demo database |
| TMDB imports | `TMDB_READ_TOKEN` |
| Razorpay test checkout | `RAZORPAY_KEY_ID` and `RAZORPAY_KEY_SECRET` from the same test key pair |
| Signed payment events | `RAZORPAY_WEBHOOK_SECRET` for `/api/public/razorpay/webhook` |
| Ticket email via Brevo | `BREVO_SMTP_LOGIN`, `BREVO_SMTP_KEY` and a verified `CINEBOOK_MAIL_FROM` |
| Direct Google OAuth | `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` with the redirect path `/login/oauth2/code/google` |

Login codes and ticket delivery use separate settings. Local staff credentials are disabled on the hosted service. To create the first administrator, follow the [verified account procedure](../vps/README.md#4-grant-the-first-administrator-access) on the hosted database.
