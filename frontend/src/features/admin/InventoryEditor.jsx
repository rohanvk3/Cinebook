"use client";
import dishStyles from "@/components/common/Dish.module.css";
import { adminApi } from "@/services/admin";
import { useState } from "react";
import { useLoad } from "@/hooks/useLoad";
import { useApp } from "@/providers/AppContext";
import { State } from "@/components/ui/State";
import CinemaPicker from "./CinemaPicker";

export function InventoryEditor() {
  const { venues, notify, run, busy } = useApp(),
    [venue, V] = useState(venues[0]?.id);
  const path = adminApi.stockPath(venue),
    req = useLoad(venue && path);
  return (
    <>
      <div className="toolbar">
        <CinemaPicker value={venue} onChange={V} />
        <button className="btn" onClick={req.reload}>
          Refresh
        </button>
      </div>
      <p className="mb-5">
        Total stock includes held and sold units. Pausing an item stops new
        orders. Existing holds keep their prices.
      </p>
      {req.data ? (
        <div className="stockgrid">
          {req.data.map((m, i) => (
            <form
              className="panel"
              key={[venue, m.id, m.price, m.units, m.active].join("-")}
              onSubmit={(e) => {
                e.preventDefault();
                const f = new FormData(e.currentTarget);
                run(async () => {
                  await adminApi.updateStock(venue, m.id, {
                    price: +f.get("price"),
                    units: +f.get("units"),
                    active: f.has("active"),
                  });
                  req.reload();
                  notify(m.name + " updated");
                });
              }}
            >
              <div className="row">
                <div
                  className={dishStyles.dish}
                  style={{
                    width: 68,
                    margin: 0,
                    backgroundPosition:
                      (i % 3) * 50 + "% " + Math.floor(i / 3) * 50 + "%",
                  }}
                />
                <div>
                  <h3>{m.name}</h3>
                  <p>
                    {m.available} available · {m.held} held · {m.sold} sold
                  </p>
                </div>
              </div>
              <div className="row">
                <label>
                  Price (₹)
                  <input
                    type="number"
                    name="price"
                    min="1"
                    max="5000"
                    required
                    defaultValue={m.price}
                  />
                </label>
                <label>
                  Total stock
                  <input
                    type="number"
                    name="units"
                    required
                    min={m.held + m.sold}
                    max="1000000"
                    defaultValue={m.units}
                  />
                </label>
              </div>
              <div className="between">
                <label className="row">
                  <input
                    style={{ width: "auto", margin: 0 }}
                    type="checkbox"
                    name="active"
                    defaultChecked={m.active}
                  />
                  On sale
                </label>
                <button disabled={busy} className="btn">
                  Save
                </button>
              </div>
            </form>
          ))}
        </div>
      ) : (
        <State {...req} />
      )}
    </>
  );
}
