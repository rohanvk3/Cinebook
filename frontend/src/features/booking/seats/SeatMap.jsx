"use client";
import { aisleAfter, seatKinds } from "@/utils/seatPlan.mjs";
import { Accessibility, UserRound } from "lucide-react";
import { useApp } from "@/providers/AppContext";
import { State } from "@/components/ui/State";
import { rupees } from "@/utils/format";
import { TIERS as tiers } from "@/constants/booking";

export default function SeatMap({ show, selection, zoomed }) {
  const { layout, occupied, closed } = selection;
  const seatRows = layout.split("/");
  return (
    <div className="planScroll">
      <div
        className={zoomed ? "plan enlarged" : "plan"}
        style={{
          "--columns": Math.max(...seatRows.map((rowLabel) => rowLabel.length)),
        }}
      >
        <div className="screen">SCREEN {show.screen}</div>
        {closed ? (
          <State error="This screening has started" />
        ) : !occupied ? (
          <State />
        ) : (
          tiers.map(([name, rows, add]) => (
            <div className={"tier " + name} key={name}>
              <h4>
                {name} · {rupees(show.price + add)}
              </h4>

              {[...rows].map((row) => (
                <SeatRow
                  key={row}
                  row={row}
                  seats={seatRows[row.charCodeAt(0) - 65]}
                  selection={selection}
                />
              ))}
            </div>
          ))
        )}
      </div>
    </div>
  );
}

function SeatRow({ row: rowLabel, seats, selection }) {
  const { selected, occupied, select } = selection;
  const { busy } = useApp();
  return (
    <div className="seatrow">
      <b>{rowLabel}</b>
      {[...seats].map((enabled, i, row) => {
        if (enabled === "0")
          return (
            <i
              className={
                "seat gapSeat" + (aisleAfter(row.length, i + 1) ? " aisle" : "")
              }
              aria-label="Blocked"
              key={i}
            />
          );
        const label = rowLabel + (i + 1),
          status =
            occupied[label] ||
            (selected.includes(label) ? "selected" : "available");
        return (
          <button
            key={label}
            className={
              "seat " +
              status +
              " kind-" +
              enabled +
              (aisleAfter(row.length, i + 1) ? " aisle" : "")
            }
            aria-pressed={status === "selected"}
            disabled={!!occupied[label] || busy}
            onClick={() => select(label)}
            aria-label={
              label +
              " " +
              status +
              (enabled === "1" ? "" : " " + seatKinds[enabled])
            }
            title={label + " · " + seatKinds[enabled] + " · " + status}
          >
            {enabled === "W" ? (
              <Accessibility size={18} />
            ) : enabled === "C" ? (
              <UserRound size={16} />
            ) : (
              i + 1
            )}
          </button>
        );
      })}
    </div>
  );
}
