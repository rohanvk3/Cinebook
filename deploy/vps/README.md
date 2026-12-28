# Deploy CineBook on a Linux VPS

This guide targets a dedicated Ubuntu or Debian VPS with systemd, a domain pointing at its public IP and an operator with sudo access. It uses a single Next.js process, a single Spring Boot process, PostgreSQL and Caddy. The browser uses one HTTPS origin. Payments stay simulated or in Razorpay test mode.

## 1. Prerequisites

Use a system-wide JDK 17 with /usr/bin/java, Node.js 22.14+ or 24 LTS on the system service PATH, npm, PostgreSQL 16+, Caddy 2, OpenSSL, tar and curl. Keep the database and both apps on loopback. Allow external traffic to ports 80 and 443 and retain your administrative SSH access. Use a host without another application on ports 3000 or 8080. Run the following in the project root on Linux.

```bash
java -version
javac -version
node --version
sudo /usr/bin/env node --version
caddy version
sudo systemctl enable --now postgresql
sudo useradd --system --user-group --home-dir /opt/cinebook --shell /usr/sbin/nologin cinebook
sudo install -d -m 755 /opt/cinebook/releases
sudo install -d -m 700 /etc/cinebook
sudo -u postgres createuser --pwprompt cinebook
sudo -u postgres createdb --owner=cinebook cinebook
sudo install -m 600 deploy/vps/api.env.example /etc/cinebook/api.env
openssl rand -base64 32
sudoedit /etc/cinebook/api.env
```

Do the user, database and environment file steps once. Enter the new database role password in DB_PASSWORD and the generated Base64 text in CINEBOOK_SIGNING_KEY. Set CINEBOOK_UI_ORIGIN to your exact HTTPS origin without the trailing slash. Use single quotes for values with spaces. Keep this file on the server under root ownership. No frontend secret is needed. The prod profile requires a dedicated database, omits the demo records and rejects the sample accounts. Flyway creates the schema using the application role. Back up the database before each upgrade.

Leave CINEBOOK_OTP_MODE disabled until you have configured the SMTP settings in the template. Set it to smtp to send codes to account addresses. Set CINEBOOK_MAIL_MODE=account for QR ticket delivery and verify credentials in Admin → Integrations. The local Windows setup file is ignored in the prod profile. Local OTP files and forwarding all tickets to CINEBOOK_MAIL_TO are blocked in prod. Optional Google sign-in needs your domain followed by /login/oauth2/code/google registered as its redirect URI. Keep provider test credentials outside the repo. For Razorpay webhooks, set a separate RAZORPAY_WEBHOOK_SECRET and use the HTTPS endpoint /api/public/razorpay/webhook.

## 2. Build and activate

Build from a clean checkout with no environment files under frontend. The artifact contains a Spring Boot JAR and a standalone Next.js build with its public assets. Linux and CPU architecture must match the target host. Run the build as your normal user. Use the source checkout for the service templates. Run the remaining commands from the same shell.

```bash
bash deploy/vps/build.sh
version=$(date -u +%Y%m%dT%H%M%SZ)
dest=/opt/cinebook/releases/$version
sudo install -d -m 755 "$dest"
sudo tar --no-same-owner -xzf release/cinebook-linux.tar.gz -C "$dest"
sudo chmod -R a+rX "$dest"
sudo ln -sfn "$dest" /opt/cinebook/current
sudo install -m 644 deploy/vps/systemd/*.service /etc/systemd/system/
sudo systemd-analyze verify /etc/systemd/system/cinebook-{api,web}.service
sudo systemctl daemon-reload
sudo systemctl enable cinebook-api cinebook-web
sudo systemctl restart cinebook-api cinebook-web
sudo systemctl status cinebook-api cinebook-web --no-pager
```

Wait for Started CineBook. On a new database the first check should return an empty list.

```bash
curl -fsS http://127.0.0.1:8080/api/public/movies
curl -fsS -o /dev/null http://127.0.0.1:3000/
sudo journalctl -u cinebook-api -u cinebook-web -n 60 --no-pager
```

## 3. Configure HTTPS

Replace tickets.example.com with your own hostname in the supplied site block. Save it through the commands below. Add the import line once at top level in /etc/caddy/Caddyfile. Preserve any existing site definitions.

```bash
sudo install -d -m 755 /etc/caddy/sites-enabled
sudo install -m 644 deploy/vps/Caddyfile /etc/caddy/sites-enabled/cinebook.caddy
sudoedit /etc/caddy/sites-enabled/cinebook.caddy
sudoedit /etc/caddy/Caddyfile
# Add the following line inside that file
# import /etc/caddy/sites-enabled/*.caddy
sudo caddy validate --config /etc/caddy/Caddyfile
sudo systemctl enable --now caddy
sudo systemctl reload caddy
curl -fsS https://tickets.example.com/api/public/movies
```

Use the actual domain for the curl check. Caddy terminates TLS and forwards the API, streaming seat events and OAuth routes to the JVM. The rest goes to Next.js. Avoid caching any API responses at an upstream proxy.

## 4. Grant the first administrator access

Sign in with a verified account using your configured provider. For email codes on a VPS, configure the SMTP sender, set `CINEBOOK_OTP_MODE=smtp` and restart the API. Confirm the account email in your profile before granting access. There is no default production administrator.

On a VPS, open psql with the command below. For a hosted database, open its SQL editor. Replace the example email and ID with the matching values from your account.

```bash
sudo -u postgres psql -d cinebook
```

```sql
SELECT id, email, role FROM users WHERE email='owner@example.com';
UPDATE users SET role='ADMIN', token_version=token_version+1
WHERE id=123 AND email='owner@example.com' AND verified_at IS NOT NULL AND role='CUSTOMER' RETURNING id,email,role;
```

Check exactly one matching row was updated. Use this promotion only for a new customer account. Use Admin → Owners to assign venue operators. Sign in again, add a cinema, set a layout and stock, import or create a movie, then schedule a future show. Use a second browser to check availability and make a demo booking. Run automated tests only on a disposable local database.

## 5. Updates and recovery

Before each upgrade, take a private database backup and test restores on a different database. Repeat the build and activation with a fresh release directory. Keep the previous release. To revert an application change, repoint /opt/cinebook/current at the previous compatible release and restart both services. Reverting binaries does not undo a schema change. Review the [Flyway migrations](../../backend/src/main/resources/db/migration) and prepare a migration or restore plan first. Keep signing keys and backups outside Git.

Before opening registration to a wider audience, add gateway rate limits, operational monitoring, verified sign-up, a hardened session exchange, auditable database migrations and a tested restore process. Restrict access to the demo while testing. The application has no real settlement or legal invoicing workflow.

See [Caddy reverse proxy](https://caddyserver.com/docs/caddyfile/directives/reverse_proxy), [Next.js self-hosting](https://nextjs.org/docs/app/guides/self-hosting).
