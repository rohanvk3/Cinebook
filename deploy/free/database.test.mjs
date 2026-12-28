import test from "node:test";
import assert from "node:assert/strict";
import { parseDatabase } from "./database.mjs";

test("Neon connection is decoded once and JDBC always verifies server identity", () => {
  const db = parseDatabase(
    "postgresql://demo:dummy%2Btest%23%40%25@ep-example.ap-southeast-1.aws.neon.tech/neondb?sslmode=require&channel_binding=require",
  );
  assert.equal(db.DB_USER, "demo");
  assert.equal(db.DB_PASSWORD, "dummy+test#@%");
  assert.ok(
    db.DB_URL.startsWith(
      "jdbc:postgresql://ep-example.ap-southeast-1.aws.neon.tech:5432/neondb?sslmode=verify-full&",
    ),
  );
  assert.ok(!db.DB_URL.includes("dummy"));
});

test("rejects pooling, missing credentials and malformed inputs with redacted errors", () => {
  for (const raw of [
    "postgresql://test:dummy@ep-test-pooler.aws.neon.tech/name",
    "postgresql://test:dummy@host/invalid/path",
    "not-a-url-dummy",
    "postgresql://host/neondb",
  ]) {
    assert.throws(
      () => parseDatabase(raw),
      (e) =>
        !e.message.includes("dummy") && e.message.includes("direct PostgreSQL"),
    );
  }
});
