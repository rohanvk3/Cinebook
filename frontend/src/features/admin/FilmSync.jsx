"use client";
import { tmdbApi } from "@/services/admin";
import { useState, useEffect } from "react";
import { useApp } from "@/providers/AppContext";
import { useLoad } from "@/hooks/useLoad";
import { Action, Spinner } from "@/components/ui/Progress";
import { State } from "@/components/ui/State";
import { when } from "@/utils/format";

export default function FilmSync() {
  const req = useLoad(tmdbApi.syncPath);
  const { run, refresh } = useApp();
  const [latest, set] = useState(null),
    [failure, fail] = useState(false);
  const status = latest || req.data;
  const pending = status?.configured && (status.running || status.requested);
  useEffect(() => {
    if (!pending || failure) return;
    let live = true,
      timer;
    async function check() {
      try {
        const result = await tmdbApi.status();
        if (!live) return;
        if (!result.running && !result.requested) {
          await refresh();
          if (live) set(result);
        } else timer = setTimeout(check, 2000);
      } catch {
        if (live) fail(true);
      }
    }
    timer = setTimeout(check, 1800);
    return () => {
      live = false;
      clearTimeout(timer);
    };
  }, [pending, failure]);
  if (!status) return <State {...req} />;
  return (
    <section className="panel mt-5">
      <h3>India releases</h3>
      <p className="my-2">
        Import the first page of TMDB's now-playing list and refresh ratings for
        matching films. You control showtimes and prices.
      </p>
      <div className="row flex-wrap my-4">
        <Action
          task="sync"
          className="primary"
          progress="Starting…"
          disabled={!status.configured || pending}
          onClick={() => run("sync", async () => set(await tmdbApi.sync()))}
        >
          Sync now
        </Action>
        <Action
          task="schedule"
          className="btn"
          progress="Updating…"
          disabled={!status.configured && !status.enabled}
          onClick={() =>
            run("schedule", async () =>
              set(await tmdbApi.schedule(!status.enabled)),
            )
          }
        >
          {status.enabled ? "Disable daily sync" : "Enable daily sync"}
        </Action>
      </div>
      {!status.configured ? (
        <p>Set TMDB_READ_TOKEN on the server to enable sync.</p>
      ) : failure ? (
        <button className="link" onClick={() => fail(false)}>
          Retry status check
        </button>
      ) : pending ? (
        <Spinner label="Syncing films…" />
      ) : (
        <p role="status">
          {status.enabled ? "Daily sync on" : "Daily sync off"} ·{" "}
          {status.last_run
            ? when(status.last_run) + " IST · " + status.summary
            : "No sync yet"}
        </p>
      )}
    </section>
  );
}
