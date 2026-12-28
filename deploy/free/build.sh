#!/usr/bin/env bash
# Render builds the Next.js export, then embeds it in the Spring application.
set -euo pipefail
cd "$(dirname "$0")/../.."
runtime="$PWD/.free-runtime"
mkdir -p "$runtime"
version=17.0.21.1.2
checksum=d8a350b5988f58e6186ddc1db584af170e9d56862816d4a578e9570d85307e2c
if [[ "$(uname -sm)" != "Linux x86_64" ]]; then
  echo "Use this build on Linux x86-64. For Windows use deploy/windows/Start-CineBook.cmd." >&2
  exit 1
fi
temp=$(mktemp -d)
trap 'rm -rf -- "$temp"' EXIT
curl --fail --location --silent --show-error --retry 3 \
  "https://corretto.aws/downloads/resources/$version/amazon-corretto-$version-linux-x64.tar.gz" -o "$temp/jdk.tgz"
echo "$checksum  $temp/jdk.tgz" | sha256sum -c -
mkdir "$temp/jdk"
tar -xzf "$temp/jdk.tgz" --strip-components=1 -C "$temp/jdk"
export JAVA_HOME="$temp/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
export NEXT_PUBLIC_CINEBOOK_EXPORT=1 NEXT_PUBLIC_SAME_ORIGIN=1 NEXT_TELEMETRY_DISABLED=1
unset CINEBOOK_STANDALONE DATABASE_URL CINEBOOK_SIGNING_KEY DB_PASSWORD GOOGLE_CLIENT_SECRET RAZORPAY_KEY_SECRET RAZORPAY_WEBHOOK_SECRET SPRING_MAIL_PASSWORD TMDB_READ_TOKEN BREVO_SMTP_KEY BREVO_SMTP_LOGIN CINEBOOK_MAIL_FROM
(
  cd frontend
  npm ci --include=dev --no-audit --no-fund
  npm run build
  test -s out/index.html && test -s out/tickets/open.html
)
(
  cd backend
  bash ./mvnw -Pfree-host --batch-mode --no-transfer-progress clean package
  cp target/cinebook-*.jar "$runtime/cinebook.jar"
)
# Ship a runtime only. The full JDK is discarded at the end of the build.
jlink --add-modules java.se,jdk.crypto.ec,jdk.unsupported,jdk.naming.dns,jdk.localedata,jdk.charsets,jdk.zipfs,jdk.management \
 --strip-debug --no-header-files --no-man-pages --compress=2 --output "$temp/jre"
rm -rf -- "$runtime/jre"
mv "$temp/jre" "$runtime/jre"
"$runtime/jre/bin/java" -version
