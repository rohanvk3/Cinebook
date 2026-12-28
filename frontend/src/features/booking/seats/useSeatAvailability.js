"use client";
import { useEffect, useState } from "react";
import { useApp } from "@/providers/AppContext";
import { bookingApi } from "@/services/booking";
import { SEAT_SYNC_MS } from "@/constants/booking";

// Reconnect for each screening. A background poll also catches holds expiring without a write.
export function useSeatAvailability(id, show, setSelected) {
  const { notify } = useApp();
  const [occupied, setOccupied] = useState(null);
  const [live, setLive] = useState(false);
  const [closed, setClosed] = useState(false);
  const [plan, setPlan] = useState(null);
  const layout = plan?.id === id ? plan.layout : show?.layout;
  useEffect(() => {
    if (!show) return;
    setLive(false);
    setClosed(false);
    let running = true,
      seq = 0;
    let currentLayout = show?.layout;
    async function sync() {
      const order = ++seq;
      try {
        const data = await bookingApi.seatMap(id);
        if (running && order === seq) {
          const status = Object.fromEntries(
            data.seats.map((s) => [s.label, s.status]),
          );
          setOccupied(status);
          if (currentLayout && currentLayout !== data.layout) {
            setSelected([]);
            notify(
              "The cinema updated its seating plan. Please select seats again.",
            );
          } else {
            setSelected((prev) => prev.filter((x) => !status[x]));
          }
          currentLayout = data.layout;
          setPlan({ id, layout: data.layout });
        }
      } catch {
        if (running && order === seq) setOccupied(null);
      }
    }
    const stream = bookingApi.seatUpdates(id);
    stream.onmessage = () => {
      setLive(true);
      sync();
    };
    stream.onerror = () => setLive(false);
    sync();
    // Holds can expire without writes. Periodically reconcile the clock and map.
    const timer = setInterval(() => {
      sync();
      if (show && Date.parse(show.starts) <= Date.now()) setClosed(true);
    }, SEAT_SYNC_MS);
    return () => {
      running = false;
      stream.close();
      clearInterval(timer);
    };
  }, [id, show?.starts, show?.layout, setSelected, notify]);
  return { layout, occupied, live, closed };
}
