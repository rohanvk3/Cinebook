"use client";
import { adminApi } from "@/services/admin";
import { useState } from "react";
import { useApp } from "@/providers/AppContext";
import { when, status } from "@/utils/format";
import Scanner, { validTicket } from "./Scanner";
import { ScanLine, CheckCircle2 } from "lucide-react";

export default function Gate() {
  const { run, busy, notify } = useApp(),
    [code, C] = useState(""),
    [t, set] = useState(null),
    [key, reset] = useState(0);
  function verify(value) {
    set(null);
    C(value);
    reset((k) => k + 1);
    if (!validTicket(value)) {
      notify("Enter a valid CineBook booking ID");
      return;
    }
    run("Verifying ticket…", async () => set(await adminApi.inspect(value)));
  }
  const mins = t
    ? (Date.parse(t.starts) - Date.parse(t.server_time)) / 60000
    : 0;
  const message = !t
    ? ""
    : t.cancelled
      ? "Booking cancelled"
      : t.admitted
        ? "Already admitted"
        : mins > 45
          ? "Entry opens 45 minutes before the show"
          : mins < -t.minutes
            ? "Show has ended"
            : "Ready for entry";
  return (
    <div className="split checkDesk">
      <section className="panel">
        <h2>Verify a ticket</h2>
        <p>
          Scan a CineBook QR code or enter the booking ID. Camera frames stay on
          this device.
        </p>
        <Scanner
          key={key}
          busy={busy}
          accept={verify}
          clear={() => {
            set(null);
            C("");
          }}
        />
        <form
          onSubmit={(e) => {
            e.preventDefault();
            verify(code.trim());
          }}
        >
          <label>
            Booking ID
            <input
              required
              disabled={busy}
              autoComplete="off"
              placeholder="Paste ID or use a handheld scanner"
              value={code}
              onChange={(e) => {
                set(null);
                C(e.target.value);
              }}
            />
          </label>
          <button disabled={busy} className="btn">
            <ScanLine size={17} /> Verify
          </button>
        </form>
      </section>
      <aside className="panel">
        {!t ? (
          <>
            <ScanLine className="red mb-4" size={37} />
            <h3>Awaiting ticket</h3>
            <p>
              Entry opens 45 minutes before showtime. Review the screen and
              seats before admitting a group.
            </p>
          </>
        ) : (
          <>
            <div
              className={
                "gateFlag " + (message === "Ready for entry" ? "ok" : "")
              }
            >
              {message}
            </div>
            <h2>{t.title}</h2>
            <p>
              {when(t.starts)} · {t.name}
            </p>
            <hr />
            <h3>
              Screen {t.screen} · {t.seats}
            </h3>
            <p>
              {t.seats.split(",").length} guests · {status(t)}
            </p>
            <p>
              {t.menu
                ?.filter((i) => t.items[i.id] > 0)
                .map((i) => i.name + " × " + t.items[i.id])
                .join(", ")}
            </p>
            {message === "Ready for entry" && (
              <button
                disabled={busy}
                className="primary mt-4"
                onClick={() =>
                  run("Recording entry…", async () => {
                    try {
                      set(await adminApi.admit(t.id));
                      notify("Entry recorded");
                    } catch (e) {
                      set(null);
                      throw e;
                    }
                  })
                }
              >
                <CheckCircle2 size={17} />
                Admit group
              </button>
            )}
            <button
              className="link mt-4"
              onClick={() => {
                set(null);
                C("");
              }}
            >
              Check another ticket
            </button>
          </>
        )}
      </aside>
    </div>
  );
}
