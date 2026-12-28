"use client";
import { adminApi } from "@/services/admin";
import { useState } from "react";
import { useLoad } from "@/hooks/useLoad";
import { useApp } from "@/providers/AppContext";
import { rupees } from "@/utils/format";
import { State } from "@/components/ui/State";
import { RefreshCw } from "lucide-react";

const label = (day) =>
  new Date(day + "T12:00:00+05:30").toLocaleDateString("en-IN", {
    day: "numeric",
    month: "short",
    timeZone: "Asia/Kolkata",
  });
export default function Analytics() {
  const { venues, me } = useApp();
  const [period, range] = useState(7),
    [site, venue] = useState(me.owner_theatre || ""),
    [day, pick] = useState(null);
  const req = useLoad(adminApi.analyticsPath(period, site));
  const rows = req.data?.rows || [];
  const dates = new Map(),
    titles = new Map();
  let gross = 0,
    food = 0,
    count = 0,
    cancelled = 0;
  for (const row of rows) {
    dates.set(row.day, (dates.get(row.day) || 0) + row.sales);
    if (row.title && row.sales)
      titles.set(row.title, (titles.get(row.title) || 0) + row.sales);
    gross += row.sales;
    food += row.food;
    count += row.tickets;
    cancelled += row.cancelled;
  }
  const active = dates.has(day) ? day : [...dates.keys()].at(-1);
  const peak = Math.max(1, ...dates.values());
  return (
    <>
      <div className="toolbar">
        <select
          aria-label="Reporting period"
          value={period}
          onChange={(e) => {
            range(+e.target.value);
            pick(null);
          }}
        >
          <option value="7">Last 7 days</option>
          <option value="30">Last 30 days</option>
        </select>
        <select
          aria-label="Reporting cinema"
          value={site}
          onChange={(e) => venue(e.target.value)}
        >
          {!me.owner_theatre && <option value="">All cinemas</option>}
          {venues.map((v) => (
            <option key={v.id} value={v.id}>
              {v.name} · {v.city}
            </option>
          ))}
        </select>
        <button
          className="round"
          aria-label="Refresh sales"
          onClick={req.reload}
        >
          <RefreshCw size={16} />
        </button>
      </div>
      {!req.data ? (
        <State {...req} />
      ) : (
        <>
          <div className="stats">
            {[
              ["Net sales", rupees(gross)],
              ["Tickets sold", count],
              ["Food & drinks", rupees(food)],
              ["Cancelled bookings", cancelled],
            ].map(([k, v]) => (
              <div className="panel" key={k}>
                <p>{k}</p>
                <h2>{v}</h2>
              </div>
            ))}
          </div>
          <div className="split mt-5">
            <section className="panel">
              <div className="between flex-wrap">
                <h3>Daily sales</h3>
                <b aria-live="polite">
                  {label(active)} · {rupees(dates.get(active))}
                </b>
              </div>
              <div className="salesPlot">
                {[...dates].map(([date, n], i) => (
                  <button
                    key={date}
                    aria-label={label(date) + " sales " + rupees(n)}
                    title={label(date) + " · " + rupees(n)}
                    aria-pressed={active === date}
                    onClick={() => pick(date)}
                  >
                    <span
                      style={{ height: Math.max(1, (n / peak) * 100) + "%" }}
                    />
                    {(period === 7 || i % 5 === 0) && (
                      <small>{date.slice(-2)}</small>
                    )}
                  </button>
                ))}
              </div>
              <p>
                By booking date in IST. Sales include snacks, fees and GST.
                Cancelled bookings are excluded.
              </p>
            </section>
            <section className="panel">
              <h3>Top films by sales</h3>
              {[...titles]
                .sort((a, b) => b[1] - a[1])
                .slice(0, 5)
                .map(([title, amount]) => (
                  <div key={title} className="mt-5">
                    <div className="between">
                      <b>{title}</b>
                      {rupees(amount)}
                    </div>
                    <div className="bar">
                      <i style={{ width: (amount / gross) * 100 + "%" }} />
                    </div>
                  </div>
                ))}
              {!gross && (
                <p className="mt-4">No confirmed sales in this period.</p>
              )}
            </section>
          </div>
        </>
      )}
    </>
  );
}
