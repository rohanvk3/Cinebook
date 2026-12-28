"use client";
import { adminApi } from "@/services/admin";
import { State } from "@/components/ui/State";
import { useLoad } from "@/hooks/useLoad";
import { rupees, status } from "@/utils/format";
import { RefreshCw } from "lucide-react";

export default function Overview() {
  const req = useLoad(adminApi.overviewPath);
  if (!req.data) return <State {...req} />;
  const { stats, cities, recent } = req.data;
  return (
    <>
      <div className="stats">
        {Object.entries(stats).map(([k, v]) => (
          <div className="panel" key={k}>
            <p className="capitalize">{k === "revenue" ? "Demo sales" : k}</p>
            <h2>{k === "revenue" ? rupees(v) : v}</h2>
          </div>
        ))}
      </div>
      <div className="split mt-5">
        <section className="panel">
          <div className="between">
            <h3>Recent bookings</h3>
            <button className="round" aria-label="Refresh" onClick={req.reload}>
              <RefreshCw size={15} />
            </button>
          </div>
          {recent.map((t) => (
            <div key={t.id} className="between entry">
              <div>
                <b>{t.title}</b>
                <p>
                  {t.name} · {t.seats}
                </p>
                <small className="break-all">{t.id}</small>
              </div>
              <div className="text-right">
                {rupees(t.total)}
                <p>{status(t)}</p>
              </div>
            </div>
          ))}
          {!recent.length && <p>Confirmed tickets will appear here.</p>}
        </section>
        <section className="panel">
          <h3>Sales by city</h3>
          {cities.map((c) => (
            <div className="mt-5" key={c.city}>
              <div className="between">
                <b>{c.city}</b>
                {rupees(c.revenue)}
              </div>
              <div className="bar">
                <i style={{ width: (c.revenue / stats.revenue) * 100 + "%" }} />
              </div>
            </div>
          ))}
          {!cities.length && <p>No sales yet.</p>}
        </section>
      </div>
    </>
  );
}
