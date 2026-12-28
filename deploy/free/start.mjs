import path from "node:path";
import { fileURLToPath } from "node:url";
import { parseDatabase } from "./database.mjs";
import { configureTicketMail } from "./mail.mjs";

const env = { ...process.env };
configureTicketMail(env);
const root = fileURLToPath(new URL("../../.free-runtime/", import.meta.url));
const java = path.join(root, "jre/bin/java");
if (env.DATABASE_URL) Object.assign(env, parseDatabase(env.DATABASE_URL));
delete env.DATABASE_URL;
if (
  !env.DB_USER ||
  !env.DB_PASSWORD ||
  !env.DB_URL?.startsWith("jdbc:postgresql://")
) {
  throw new Error(
    "Set DATABASE_URL to your direct Neon PostgreSQL connection string in Render.",
  );
}
env.CINEBOOK_UI_ORIGIN = (
  env.CINEBOOK_UI_ORIGIN ||
  env.RENDER_EXTERNAL_URL ||
  ""
).replace(/\/$/, "");
if (!/^https:\/\/[a-z0-9.-]+(:\d+)?$/i.test(env.CINEBOOK_UI_ORIGIN)) {
  throw new Error("Set a valid public HTTPS origin without a path.");
}
if (!env.CINEBOOK_SIGNING_KEY)
  throw new Error("The Render Blueprint must generate CINEBOOK_SIGNING_KEY.");
if (!process.execve) throw new Error("Please set NODE_VERSION to 24.");
// Replace the launcher with the JVM. There is no separate Node server to keep alive.
process.execve(
  java,
  [
    java,
    "-XX:ActiveProcessorCount=1",
    "-XX:+UseSerialGC",
    "-Xms48m",
    "-Xmx210m",
    "-Xss512k",
    "-XX:MaxDirectMemorySize=32m",
    "-XX:ReservedCodeCacheSize=40m",
    "-XX:TieredStopAtLevel=1",
    "-XX:+ExitOnOutOfMemoryError",
    "-Djava.awt.headless=true",
    "-jar",
    path.join(root, "cinebook.jar"),
    "--spring.profiles.active=prod,free",
  ],
  env,
);
