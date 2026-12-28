"use client";
import { adminApi } from "@/services/admin";
import { useState } from "react";
import { Database, History, RotateCw } from "lucide-react";
import { State } from "@/components/ui/State";
import { useLoad } from "@/hooks/useLoad";

function time(value) {
  return new Date(value).toLocaleString("en-IN", {
    timeZone: "Asia/Kolkata",
    day: "numeric",
    month: "short",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  });
}

export default function Audit() {
  const [failures, toggle] = useState(false),
    [cursors, setCursors] = useState([]);
  const before = cursors.at(-1);
  const req = useLoad(adminApi.auditPath(failures, before));
  const data = req.data,
    cache = data?.cache;
  return (
    <section className="auditDesk">
      <div className="between flex-wrap">
        <div>
          <h2>Activity log</h2>
          <p>
            Account, booking and admin actions from the last 90 days. Times in
            IST.
          </p>
        </div>
        <button
          className="btn"
          onClick={() => {
            setCursors([]);
            req.reload();
          }}
        >
          <RotateCw size={15} />
          Refresh
        </button>
      </div>
      {cache && (
        <div className="auditCache">
          <span className="row">
            <Database size={18} />
            Catalogue cache
          </span>
          <strong>{cache.mode}</strong>
          {cache.mode !== "PostgreSQL" && (
            <small>
              {cache.hits} hits · {cache.misses} misses · {cache.fallbacks}{" "}
              fallbacks since restart
            </small>
          )}
        </div>
      )}
      <div className="row filters my-4">
        {[false, true].map((flag) => (
          <button
            key={String(flag)}
            aria-pressed={failures === flag}
            className={failures === flag ? "selected" : ""}
            onClick={() => {
              toggle(flag);
              setCursors([]);
            }}
          >
            {flag ? "Failed requests" : "All activity"}
          </button>
        ))}
      </div>
      {!data ? (
        <State {...req} />
      ) : (
        <>
          {data.items.length ? (
            <ol className="auditRows">
              {data.items.map((row) => (
                <li key={row.id}>
                  <div>
                    <strong>
                      {row.event.toLowerCase().replaceAll("_", " ")}
                    </strong>
                    <small>{time(row.occurred)}</small>
                  </div>
                  <div>
                    <code>
                      {row.method} {row.route}
                    </code>
                    <small>Request {row.request_id}</small>
                  </div>
                  <span>{row.actor ? "User #" + row.actor : "Anonymous"}</span>
                  <b className={row.status >= 400 ? "bad" : ""}>{row.status}</b>
                </li>
              ))}
            </ol>
          ) : (
            <div className="empty">
              <History size={22} />
              No matching activity.
            </div>
          )}
          <nav className="between mt-5" aria-label="Activity pages">
            <button
              className="btn"
              disabled={!before}
              onClick={() => setCursors(cursors.slice(0, -1))}
            >
              Newer
            </button>
            <small>Page {cursors.length + 1}</small>
            <button
              className="btn"
              disabled={!data.hasMore}
              onClick={() => setCursors([...cursors, data.items.at(-1).id])}
            >
              Older
            </button>
          </nav>
        </>
      )}
    </section>
  );
}
