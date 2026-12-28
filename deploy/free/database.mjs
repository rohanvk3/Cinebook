// Never include the input URL or its password in error messages, process arguments or logs.
export function parseDatabase(raw) {
  try {
    const url = new URL(raw.trim());
    const db = decodeURIComponent(url.pathname.slice(1));
    if (
      !["postgres:", "postgresql:"].includes(url.protocol) ||
      !url.username ||
      !url.password ||
      !/^[a-z0-9.-]+$/i.test(url.hostname) ||
      !/^[a-z0-9_-]+$/i.test(db) ||
      url.hash ||
      url.hostname.includes("-pooler.")
    ) {
      throw new Error();
    }
    // Use Java's trusted CA store plus hostname verification. Do not pass arbitrary URI options to JDBC.
    return {
      DB_USER: decodeURIComponent(url.username),
      DB_PASSWORD: decodeURIComponent(url.password),
      DB_URL:
        "jdbc:postgresql://" +
        url.hostname +
        ":" +
        (url.port || "5432") +
        "/" +
        db +
        "?sslmode=verify-full&sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory&connectTimeout=15&tcpKeepAlive=true",
    };
  } catch {
    throw new Error(
      "Use a direct PostgreSQL URL. In Neon Connect choose Connection string and turn Connection pooling off.",
    );
  }
}
