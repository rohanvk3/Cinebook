"use client";
import { adminApi } from "@/services/admin";
import { useState } from "react";
import { useApp } from "@/providers/AppContext";
import { rupees, when } from "@/utils/format";
import { Plus, Trash2, CalendarDays } from "lucide-react";
import { Action } from "@/components/ui/Progress";

function localDate(offset) {
  return new Date(Date.now() + 19800000 + 86400000 * offset)
    .toISOString()
    .slice(0, 10);
}
export default function Batch() {
  const { venues, movies, run, refresh, notify } = useApp();
  const [form, set] = useState({
    movie: movies[0]?.id,
    theatre: venues[0]?.id,
    screen: 1,
    format: "2D",
    price: 180,
    weekend: 15,
    evening: 10,
    first: localDate(1),
    days: 3,
  });
  const [slots, change] = useState(["11:00", "15:00", "19:00"]);
  const [last, done] = useState(null);
  function bind(k) {
    return {
      value: form[k] ?? "",
      name: k,
      required: true,
      onChange: (e) => {
        set({ ...form, [k]: e.target.value });
        done(null);
      },
    };
  }
  const all = [];
  const { first, days, weekend, evening, price } = form;
  for (let i = 0; i < Math.min(+days, 14); i++) {
    for (const time of slots) {
      if (!first || !time || !/^\d{4}-\d{2}-\d{2}$/.test(first)) continue;
      const day = new Date(first + "T00:00Z");
      day.setUTCDate(day.getUTCDate() + i);
      const start = new Date(
        day.toISOString().slice(0, 10) + "T" + time + ":00+05:30",
      );
      if (!Number.isFinite(start.getTime())) continue;
      const boost = Math.max(
        [0, 6].includes(day.getUTCDay()) ? +weekend : 0,
        time >= "18:00" && time < "22:00" ? +evening : 0,
      );
      all.push({
        start: start.toISOString(),
        amount: Math.round((+price * (100 + boost)) / 100),
        boost,
      });
    }
  }
  all.sort((a, b) => a.start.localeCompare(b.start));
  const duration = movies.find((m) => m.id === +form.movie)?.minutes || 0;
  const clash = all.some(
    (s, i) =>
      i > 0 &&
      Date.parse(s.start) - Date.parse(all[i - 1].start) < duration * 60000,
  );
  function submit(e) {
    e.preventDefault();
    const { first, days, ...data } = form;
    run("publish", async () => {
      const result = await adminApi.publishBatch({
        ...data,
        starts: all.map((x) => x.start),
      });
      done(result.length);
      notify(result.length + " shows published");
      await refresh();
    });
  }
  if (!venues.length || !movies.length)
    return <p>Add a cinema and film before scheduling.</p>;
  return (
    <form className="split batch" onSubmit={submit}>
      <div className="panel">
        <h2>Schedule multiple shows</h2>
        <label>
          Film
          <select {...bind("movie")}>
            {movies.map((m) => (
              <option key={m.id} value={m.id}>
                {m.title} · {m.minutes} min
              </option>
            ))}
          </select>
        </label>
        <label>
          Cinema
          <select {...bind("theatre")}>
            {venues.map((v) => (
              <option key={v.id} value={v.id}>
                {v.name} · {v.city}
              </option>
            ))}
          </select>
        </label>
        <div className="vFields">
          <label>
            Screen
            <input type="number" min="1" max="50" {...bind("screen")} />
          </label>
          <label>
            Format
            <select {...bind("format")}>
              {["2D", "3D", "IMAX 2D", "4DX"].map((x) => (
                <option key={x}>{x}</option>
              ))}
            </select>
          </label>
          <label>
            First date
            <input
              type="date"
              min={localDate(0)}
              max="9999-12-16"
              {...bind("first")}
            />
          </label>
          <label>
            Days in a row
            <input type="number" min="1" max="14" {...bind("days")} />
          </label>
        </div>
        <div className="between my-3">
          <b>Daily times · IST</b>
          <button
            type="button"
            className="link"
            onClick={() => {
              change([...slots, ""]);
              done(null);
            }}
            disabled={slots.length >= 4}
          >
            <Plus size={15} />
            Add time
          </button>
        </div>
        <div className="vFields">
          {slots.map((time, i) => (
            <div key={i} className="row">
              <input
                required
                aria-label={"Time " + (i + 1)}
                type="time"
                value={time}
                onChange={(e) => {
                  change(slots.map((x, j) => (j === i ? e.target.value : x)));
                  done(null);
                }}
              />
              {slots.length > 1 && (
                <button
                  type="button"
                  aria-label={"Remove time " + (i + 1)}
                  onClick={() => {
                    change(slots.filter((_, j) => j !== i));
                    done(null);
                  }}
                >
                  <Trash2 size={16} />
                </button>
              )}
            </div>
          ))}
        </div>
        <h3 className="mt-5">Classic seat pricing</h3>
        <div className="vFields">
          {[
            ["price", "Base price (₹)"],
            ["weekend", "Weekend (%)"],
            ["evening", "Evening (%)"],
          ].map(([k, label]) => (
            <label key={k}>
              {label}
              <input
                {...bind(k)}
                type="number"
                min={k === "price" ? 1 : 0}
                max={k === "price" ? 10000 : 100}
              />
            </label>
          ))}
        </div>
        <p>
          Saturday and Sunday count as weekends. Evening runs from 6 pm until 10
          pm IST. Only the larger increase applies. Use 0 for flat prices.
        </p>
      </div>
      <aside className="panel">
        <h3 className="row">
          <CalendarDays size={19} /> {all.length} shows · Preview
        </h3>
        <div className="batchRows">
          {all.map((s, i) => (
            <div className="between entry" key={i}>
              <span>{when(s.start)}</span>
              <b>
                {s.boost > 0 && <small>+{s.boost}% · </small>}
                {rupees(s.amount)}
              </b>
            </div>
          ))}
        </div>
        {clash ? (
          <p role="alert" className="red">
            These times overlap. Allow {duration} minutes per show.
          </p>
        ) : (
          <p>Any conflict with a published show cancels this entire batch.</p>
        )}
        <Action
          className="primary w-full mt-3"
          task="publish"
          progress="Publishing…"
          disabled={clash || !!last || !all.length}
        >
          {last ? last + " shows published" : "Publish shows"}
        </Action>
      </aside>
    </form>
  );
}
