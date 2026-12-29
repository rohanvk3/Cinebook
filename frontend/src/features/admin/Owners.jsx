"use client";
import { adminApi } from "@/services/admin";
import { useApp } from "@/providers/AppContext";
import { useLoad } from "@/hooks/useLoad";
import { State } from "@/components/ui/State";
import Link from "next/link";

export default function Owners() {
  const { venues, notify, run, busy } = useApp(),
    req = useLoad(adminApi.ownersPath);
  function submit(e) {
    e.preventDefault();
    const form = e.currentTarget,
      data = Object.fromEntries(new FormData(form));
    const site = venues.find((v) => v.id === +data.theatre);
    if (
      !window.confirm(
        "Give " +
          data.email +
          " access to schedules, sales and admissions at " +
          site.name +
          "?",
      )
    )
      return;
    run(async () => {
      await adminApi.assignOwner(data);
      form.reset();
      req.reload();
      notify("Assigned. Ask the owner to sign in again.");
    });
  }
  return (
    <div className="split">
      <section className="panel">
        <h2>Cinema owners</h2>
        {req.data ? (
          req.data.map((o) => (
            <div key={o.id} className="entry between flex-wrap">
              <div>
                <b>
                  {o.name} · {o.cinema}
                </b>
                <p className="break-all">
                  {o.email} · {o.city}
                </p>
              </div>
              {o.email === "owner@cine.test" ? (
                <small>Demo</small>
              ) : (
                <button
                  className="link"
                  disabled={busy}
                  onClick={() => {
                    if (confirm("Remove " + o.email + "'s access?"))
                      run(async () => {
                        await adminApi.revokeOwner(o.id);
                        req.reload();
                        notify("Access removed");
                      });
                  }}
                >
                  Revoke
                </button>
              )}
            </div>
          ))
        ) : (
          <State {...req} />
        )}
        {req.data?.length === 0 && <p>No owners assigned yet.</p>}
      </section>
      <form className="panel" onSubmit={submit}>
        <h3>Assign a cinema</h3>
        <p>
          Ask the owner to sign in to CineBook once with their own email.
          Assigning a cinema signs them out. They can then sign in again at
          /owner to manage just that cinema.
        </p>
        <label>
          Registered email
          <input type="email" name="email" required />
        </label>
        <label>
          Cinema
          <select name="theatre" defaultValue="" required>
            <option value="" disabled>
              Choose a cinema
            </option>
            {venues.map((t) => (
              <option key={t.id} value={t.id}>
                {t.name} · {t.city}
              </option>
            ))}
          </select>
        </label>
        <button disabled={busy || !venues.length} className="primary">
          Assign owner
        </button>
        <Link className="link" href="/owner">
          Owner sign in ↗
        </Link>
      </form>
    </div>
  );
}
