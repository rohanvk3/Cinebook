"use client";
import { adminApi } from "@/services/admin";
import { aisleAfter, seatKinds } from "@/utils/seatPlan.mjs";
import { Accessibility, UserRound } from "lucide-react";
import { useState } from "react";
import { useLoad } from "@/hooks/useLoad";
import { useApp } from "@/providers/AppContext";
import { State } from "@/components/ui/State";
import CinemaPicker from "./CinemaPicker";

export function ScreenEditor() {
  const { venues } = useApp(),
    [venue, V] = useState(venues[0]?.id),
    [screen, S] = useState(1);
  const path = adminApi.layoutPath(venue, screen),
    req = useLoad(venue && path);
  return (
    <>
      <div className="toolbar">
        <CinemaPicker value={venue} onChange={V} />
        <select
          aria-label="Screen"
          value={screen}
          onChange={(e) => S(+e.target.value)}
        >
          {Array.from({ length: 50 }, (_, i) => (
            <option value={i + 1} key={i}>
              Screen {i + 1}
            </option>
          ))}
        </select>
      </div>
      {req.data ? (
        <Layout
          key={path}
          venue={venue}
          initial={req.data.layout}
          screen={screen}
        />
      ) : (
        <State {...req} />
      )}
    </>
  );
}
function Layout({ venue, initial, screen }) {
  const [rows, set] = useState(initial.split("/")),
    { run, notify, busy } = useApp();
  const [tool, setTool] = useState("toggle");
  const [history, remember] = useState([]),
    [last, saved] = useState(initial);
  function change(next) {
    remember((previous) => [...previous.slice(-29), rows]);
    set(next);
  }
  const capacity = rows.join("").replaceAll("0", "").length;
  const wheelchair = rows.join("").split("W").length - 1;
  function replace(i, v) {
    change(rows.map((r, j) => (i === j ? v : r)));
  }
  return (
    <section className="panel screenEditor">
      <div className="between">
        <div>
          <h2>{capacity} seats</h2>
          <p>
            Including {wheelchair} wheelchair{" "}
            {wheelchair === 1 ? "space" : "spaces"}
          </p>
        </div>
        <button
          disabled={busy || !capacity}
          className="primary"
          onClick={() =>
            run(async () => {
              const r = await adminApi.updateLayout(
                venue,
                screen,
                rows.join("/"),
              );
              notify("Layout saved · " + r.updated + " unsold shows updated");
              remember([]);
              saved(rows.join("/"));
            })
          }
        >
          Save layout
        </button>
      </div>
      <p>
        Choose a tool, then select a position on the map. Active holds and
        booked screenings keep their original layout.
      </p>
      <div className="row flex-wrap layoutTools">
        {[
          ["Compact", 8],
          ["Standard", 10],
          ["Wide", 14],
        ].map(([title, n]) => (
          <button
            key={n}
            className="btn"
            onClick={() => change(Array(8).fill("1".repeat(n)))}
          >
            {title} · {n * 8}
          </button>
        ))}
        <button
          className="link"
          disabled={!history.length}
          onClick={() => {
            set(history.at(-1));
            remember(history.slice(0, -1));
          }}
        >
          Undo
        </button>
        <button
          className="link"
          disabled={rows.join("/") === last}
          onClick={() => change(last.split("/"))}
        >
          Reset
        </button>
      </div>
      <div
        className="seatTools row flex-wrap"
        role="group"
        aria-label="Layout tools"
      >
        {Object.entries({
          toggle: "Block / restore",
          W: seatKinds.W,
          C: seatKinds.C,
        }).map(([key, label]) => (
          <button
            key={key}
            className="btn"
            aria-pressed={tool === key}
            onClick={() => setTool(key)}
          >
            {key === "W" && <Accessibility size={16} />}
            {key === "C" && <UserRound size={16} />}
            {label}
          </button>
        ))}
      </div>
      <p>
        Place companion seats beside wheelchair spaces on the same side of the
        aisle. Tap a marked space again to restore a regular seat.
      </p>
      <div className="screen">SCREEN {screen}</div>
      <div className="overflow-auto">
        {rows.map((row, i) => (
          <div key={i} className="row editorrow">
            <b>{"ABCDEFGH"[i]}</b>
            <select
              aria-label={"Width of row " + "ABCDEFGH"[i]}
              value={row.length}
              onChange={(e) =>
                replace(
                  i,
                  row.padEnd(+e.target.value, "1").slice(0, +e.target.value),
                )
              }
            >
              {Array.from({ length: 11 }, (_, n) => (
                <option key={n}>{n + 4}</option>
              ))}
            </select>
            {[...row].map((x, j) => (
              <button
                className={
                  "seat " +
                  (x === "0" ? "booked" : "available") +
                  " kind-" +
                  x +
                  (aisleAfter(row.length, j + 1) ? " editorAisle" : "")
                }
                key={j}
                disabled={busy}
                aria-label={"ABCDEFGH"[i] + (j + 1) + " " + seatKinds[x]}
                title={seatKinds[x]}
                aria-pressed={tool === "toggle" ? x !== "0" : x === tool}
                onClick={() =>
                  replace(
                    i,
                    row.slice(0, j) +
                      (tool === "toggle"
                        ? x === "0"
                          ? "1"
                          : "0"
                        : x === tool
                          ? "1"
                          : tool) +
                      row.slice(j + 1),
                  )
                }
              >
                {x === "W" ? (
                  <Accessibility size={17} />
                ) : x === "C" ? (
                  <UserRound size={16} />
                ) : x === "1" ? (
                  j + 1
                ) : (
                  "×"
                )}
              </button>
            ))}
          </div>
        ))}
      </div>
    </section>
  );
}
