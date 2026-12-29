"use client";
import dishStyles from "@/components/common/Dish.module.css";
import styles from "./Concessions.module.css";
import { useState } from "react";
import { Minus, Plus } from "lucide-react";
import { rupees, unique } from "@/utils/format";

export function Menu({ ticket, busy, save }) {
  const [category, select] = useState("All");
  return (
    <section className="panel">
      <div className="between">
        <h3>Food & drinks</h3>
        <small>Pick up at the counter</small>
      </div>
      <div className="row filters my-4 flex-wrap">
        {["All", ...unique(ticket.menu.map((x) => x.category))].map((c) => (
          <button
            key={c}
            className={category === c ? "selected" : ""}
            onClick={() => select(c)}
          >
            {c}
          </button>
        ))}
      </div>
      <div className={styles.foodgrid}>
        {ticket.menu.map((item, i) => {
          if (category !== "All" && item.category !== category) return null;
          const qty = ticket.items[item.id] || 0;
          function change(n) {
            save({ ...ticket.items, [item.id]: n }, ticket.offer_code || "");
          }
          return (
            <article key={item.id}>
              <div
                role="img"
                aria-label={item.name}
                className={dishStyles.dish}
                style={{
                  backgroundPosition:
                    (i % 3) * 50 + "% " + Math.floor(i / 3) * 50 + "%",
                }}
              />
              <b>{item.name}</b>
              <p className="text-xs">
                {!item.active
                  ? "Paused"
                  : item.available === 0
                    ? "Sold out"
                    : item.available - qty + " left"}
              </p>
              <div className="between">
                <span>{rupees(item.price)}</span>
                <div className={"row" + " " + styles.counter}>
                  {qty > 0 && (
                    <>
                      <button
                        aria-label={"Remove " + item.id}
                        disabled={busy}
                        onClick={() => change(qty - 1)}
                      >
                        <Minus size={14} />
                      </button>
                      {qty}
                    </>
                  )}
                  <button
                    aria-label={"Add " + item.id}
                    disabled={busy || qty >= Math.min(item.available, 6)}
                    onClick={() => change(qty + 1)}
                  >
                    {!qty && "Add"}
                    <Plus size={14} />
                  </button>
                </div>
              </div>
            </article>
          );
        })}
      </div>
    </section>
  );
}
const money = (p) => "₹" + (p / 100).toFixed(2);
export function Bill({ ticket }) {
  return (
    <>
      {ticket.menu
        .filter((x) => ticket.items[x.id] > 0)
        .map((x) => (
          <div key={x.id} className="between sub">
            {x.name} × {ticket.items[x.id]}
            <b>{rupees(ticket.items[x.id] * x.price)}</b>
          </div>
        ))}
      <details className={styles.tax} open={!ticket.confirmed}>
        <summary>
          GST included · {money(ticket.gst.cgst + ticket.gst.sgst)}
        </summary>
        {ticket.gst.lines.map((l) => (
          <div className="between" key={l.label + l.rate}>
            {l.label} · {l.rate}% <span>{money(l.tax)}</span>
          </div>
        ))}
        <hr />
        <div className="between">
          Taxable value<b>{money(ticket.gst.taxable)}</b>
        </div>
        <div className="between">
          CGST<b>{money(ticket.gst.cgst)}</b>
        </div>
        <div className="between">
          SGST<b>{money(ticket.gst.sgst)}</b>
        </div>
      </details>
    </>
  );
}
