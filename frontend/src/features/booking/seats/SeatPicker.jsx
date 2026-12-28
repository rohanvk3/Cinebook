"use client";
import { accessiblePair } from "@/utils/seatPlan.mjs";
import {
  Accessibility,
  Users,
  UserRound,
  Sparkles,
  ZoomIn,
  ZoomOut,
} from "lucide-react";
import { useState } from "react";
import { useApp } from "@/providers/AppContext";
import { rupees } from "@/utils/format";
import { TIERS as tiers, MAX_SEATS } from "@/constants/booking";

export default function SeatPicker({ show, selection, zoomed, setZoomed }) {
  const { layout, occupied, closed, setSelected, suggest } = selection;
  const { busy } = useApp();
  const [count, setCount] = useState(2);
  const [tier, setTier] = useState("DEF");
  const hasBay = layout.includes("W");
  const hasCompanion = layout.includes("C");
  const pair = occupied && accessiblePair(layout, occupied);

  return (
    <>
      <div className="picker row">
        <Users size={18} />
        <select
          aria-label="Group size"
          value={count}
          onChange={(e) => setCount(+e.target.value)}
        >
          {Array.from({ length: MAX_SEATS }, (_, index) => index + 1).map(
            (n) => (
              <option key={n} value={n}>
                {n} {n === 1 ? "seat" : "seats"}
              </option>
            ),
          )}
        </select>
        <select
          aria-label="Seating section"
          value={tier}
          onChange={(e) => setTier(e.target.value)}
        >
          {tiers.map(([name, rows, extra]) => (
            <option key={rows} value={rows}>
              {name} · {rupees(show.price + extra)}
            </option>
          ))}
          <option value="ABCDEFGH">Any section</option>
        </select>
        <button
          className="btn"
          disabled={busy || !occupied || closed}
          onClick={() => suggest(count, tier)}
        >
          <Sparkles size={15} />
          Find together
        </button>
        <button
          className="round"
          aria-label={zoomed ? "Fit seating plan" : "Zoom in"}
          aria-pressed={zoomed}
          onClick={() => setZoomed(!zoomed)}
        >
          {zoomed ? <ZoomOut size={18} /> : <ZoomIn size={18} />}
        </button>
      </div>
      <div className="legend row">
        {["Available", "Selected", "Held", "Booked"].map((x) => (
          <span className="row" key={x}>
            <i className={"seat " + x.toLowerCase()} />
            {x}
          </span>
        ))}
      </div>
      {(hasBay || hasCompanion) && (
        <div className="accessInfo">
          <div className="row flex-wrap">
            {hasBay && (
              <span className="row">
                <Accessibility size={17} /> Wheelchair space
              </span>
            )}
            {hasCompanion && (
              <span className="row">
                <UserRound size={16} /> Companion
              </span>
            )}
          </div>
          {hasBay && hasCompanion && (
            <button
              className="link"
              disabled={busy || closed || !pair?.length}
              onClick={() => setSelected(pair)}
            >
              {occupied && !pair.length
                ? "No pairs available"
                : "Select accessible pair"}
            </button>
          )}
        </div>
      )}
    </>
  );
}
