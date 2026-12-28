"use client";
import { kindAt, seatKinds } from "@/utils/seatPlan.mjs";
import { Action } from "@/components/ui/Progress";
import { Armchair, ArrowRight } from "lucide-react";
import { useApp } from "@/providers/AppContext";
import { Poster } from "@/components/common/Poster";
import { when, find, rupees } from "@/utils/format";
import { TIERS as tiers, BOOKING_FEE, MAX_SEATS } from "@/constants/booking";

export default function SeatSummary({ show, selection }) {
  const { movies, busy, me } = useApp();
  const { layout, selected, total, occupied, closed, select, hold } = selection;
  return (
    <aside className="panel summary">
      <div className="row">
        <Poster small movie={find(movies, show.movie)} />
        <div>
          <h3>{show.title}</h3>
          <p>
            {show.language} · {show.format} · {show.certificate}
          </p>
        </div>
      </div>
      <hr />
      <b>{show.name}</b>
      <p>
        {show.city} · Screen {show.screen}
      </p>
      <p>{when(show.starts)}</p>
      <hr />
      <div className="row">
        <Armchair size={19} />
        <b>
          {selected.length} of {MAX_SEATS} seats
        </b>
      </div>
      <div className="row flex-wrap my-3">
        {selected.map((s) => (
          <button className="chip" key={s} onClick={() => select(s)}>
            {s} {kindAt(layout, s) !== "1" && seatKinds[kindAt(layout, s)]} ×
          </button>
        ))}
      </div>
      {selected.some((s) => kindAt(layout, s) === "W") && (
        <p className="wheelchairNote">
          A wheelchair space has no fixed seat. Select it only if you are
          bringing a wheelchair.
        </p>
      )}
      {tiers.map(([name, rows, add]) => {
        const n = selected.filter((x) => rows.includes(x[0])).length;
        return (
          n > 0 && (
            <div className="between sub" key={name}>
              {n} × {name}
              <b>{rupees(n * (show.price + add))}</b>
            </div>
          )
        );
      })}
      <div className="between sub">
        Booking fee<b>{rupees(selected.length * BOOKING_FEE)}</b>
      </div>
      <Action
        task="hold"
        progress="Holding seats…"
        disabled={busy || !occupied || !selected.length || closed}
        className="primary w-full my-3"
        onClick={hold}
      >
        {me ? "Continue" : "Sign in to continue"} ·{" "}
        {rupees(total + selected.length * BOOKING_FEE)} <ArrowRight size={16} />
      </Action>
      <p className="text-xs">
        Seats are held for up to five minutes once you continue to checkout.
      </p>
    </aside>
  );
}
