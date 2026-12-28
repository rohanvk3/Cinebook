"use client";
import { detailLink } from "@/lib/links";
import { bestGroup, kindAt } from "@/utils/seatPlan.mjs";
import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { useApp } from "@/providers/AppContext";
import { bookingApi } from "@/services/booking";
import { TIERS as tiers, MAX_SEATS, SEAT_RESUME_MS } from "@/constants/booking";
import { useSeatAvailability } from "./useSeatAvailability";

const extra = (seat) => tiers.find(([, rows]) => rows.includes(seat[0]))[2];

export function useSeatSelection(id, show) {
  const router = useRouter();
  const { me, login, notify, run } = useApp();
  const [selected, setSelected] = useState([]);
  const { layout, occupied, live, closed } = useSeatAvailability(
    id,
    show,
    setSelected,
  );
  useEffect(() => {
    const saved = sessionStorage.getItem("cineResumeSeats");
    if (saved && me && show?.layout) {
      sessionStorage.removeItem("cineResumeSeats");
      try {
        const last = JSON.parse(saved);
        if (
          String(last.id) === String(id) &&
          last.until > Date.now() &&
          Array.isArray(last.pick)
        ) {
          setSelected(
            last.pick
              .filter(
                (x) =>
                  typeof x === "string" &&
                  /^[A-H][1-9][0-9]?$/.test(x) &&
                  ["1", "W", "C"].includes(kindAt(show.layout, x)) &&
                  (!last.layout || last.layout === show.layout),
              )
              .slice(0, MAX_SEATS),
          );
        }
      } catch {
        /* Ignore an expired or invalid selection. */
      }
    }

    if (occupied)
      setSelected((previous) => previous.filter((label) => !occupied[label]));
  }, [id, me?.email, show?.layout]);
  const total = selected.reduce(
    (sum, seat) => sum + show.price + extra(seat),
    0,
  );
  function select(x) {
    if (selected.includes(x)) setSelected(selected.filter((s) => s !== x));
    else if (selected.length < MAX_SEATS) setSelected([...selected, x]);
    else notify("Up to eight seats per ticket");
  }
  function suggest(count, tier) {
    const result = bestGroup(layout, occupied, count, tier);
    if (!result.length)
      return notify(
        "No adjacent seats here. Try a different section or a smaller group.",
      );
    setSelected(result);
  }
  function hold() {
    if (!me) {
      sessionStorage.setItem(
        "cineResumeSeats",
        JSON.stringify({
          id,
          pick: selected,
          layout,
          until: Date.now() + SEAT_RESUME_MS,
        }),
      );
      return login();
    }
    run("hold", async () => {
      const ticket = await bookingApi.hold(id, selected, layout);
      router.push(detailLink("tickets", ticket.id));
    });
  }

  return {
    selected,
    setSelected,
    total,
    select,
    suggest,
    hold,
    layout,
    occupied,
    live,
    closed,
  };
}
