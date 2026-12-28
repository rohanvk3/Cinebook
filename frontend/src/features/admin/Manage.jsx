"use client";
import { adminApi } from "@/services/admin";
import { catalogApi } from "@/services/catalog";
import { useState } from "react";
import { useApp } from "@/providers/AppContext";
import { Poster } from "@/components/common/Poster";
import { Search } from "@/components/ui/Search";
import { State } from "@/components/ui/State";
import { useLoad } from "@/hooks/useLoad";
import { when, time, day, unique, rupees } from "@/utils/format";
import { Plus, Pencil, Trash2 } from "lucide-react";

const labels = { movies: "Movie", theatres: "Cinema", shows: "Show" };
export default function Manage({ kind }) {
  const { movies, venues, refresh, run, notify, busy } = useApp();
  const [editing, edit] = useState(null),
    [q, Q] = useState(""),
    [venue, V] = useState(venues[0]?.id),
    [date, D] = useState("");
  const isShow = kind === "shows",
    film = kind === "movies",
    shows = useLoad(isShow && venue ? catalogApi.cinemaShowsPath(venue) : null);
  const days = unique((shows.data || []).map((s) => day(s.starts))),
    selected = days.includes(date) ? date : days[0];
  const list = (
    isShow
      ? (shows.data || []).filter((s) => day(s.starts) === selected)
      : film
        ? movies
        : venues
  ).filter((x) =>
    [x.title, x.name, x.city, x.language]
      .join(" ")
      .toLowerCase()
      .includes(q.trim().toLowerCase()),
  );
  async function done(message) {
    await refresh();
    if (isShow) shows.reload();
    notify(message);
    edit(null);
  }
  function remove(x) {
    if (
      window.confirm(
        "Remove " +
          (x.title || x.name) +
          (isShow ? " at " + when(x.starts) : "") +
          "?",
      )
    )
      run("Removing record…", async () => {
        await adminApi.remove(kind, x.id);
        await done("Removed");
      });
  }
  function submit(e) {
    e.preventDefault();
    const f = e.currentTarget,
      data = Object.fromEntries(new FormData(f));
    run(async () => {
      if (isShow) data.starts = new Date(data.starts + "+05:30").toISOString();
      if (film) {
        data.art = editing.art || 1;
        data.poster = editing.poster || null;
        const file = f.querySelector("[type=file]").files[0];
        if (file) {
          if (file.size > 360000) throw Error("Use a poster under 360 KB");
          data.poster = await new Promise((ok, fail) => {
            const r = new FileReader();
            r.onload = () => ok(r.result);
            r.onerror = fail;
            r.readAsDataURL(file);
          });
        }
        if (!editing.id && !data.poster) throw Error("Choose a poster file");
      }
      await adminApi.save(kind, editing.id, data);
      if (isShow) {
        V(+data.theatre);
        D(day(data.starts));
      }
      Q("");
      await done("Changes saved");
    });
  }
  if (editing)
    return (
      <section className="panel narrow">
        <div className="between">
          <h3>
            {editing.id ? "Edit" : "Add"} {labels[kind].toLowerCase()}
          </h3>
          <button onClick={() => edit(null)}>Cancel</button>
        </div>
        <form onSubmit={submit}>
          {film ? (
            <>
              {[
                "title",
                "language",
                "genre",
                "certificate",
                "minutes",
                "director",
                "actors",
              ].map((k) => (
                <label key={k}>
                  {k === "actors" ? "Cast" : k}
                  <input
                    name={k}
                    required
                    defaultValue={editing[k] || ""}
                    type={k === "minutes" ? "number" : "text"}
                    min="1"
                    max="240"
                  />
                </label>
              ))}
              <label>
                YouTube trailer ID (optional)
                <input
                  name="trailer"
                  maxLength={11}
                  pattern="[A-Za-z0-9_\-]{11}"
                  placeholder="11 characters after watch?v="
                  defaultValue={editing.trailer || ""}
                />{" "}
              </label>
              <label>
                Synopsis
                <textarea name="story" defaultValue={editing.story} required />
              </label>
              <label>
                Poster · 2:3 JPEG, PNG or WebP up to 360 KB
                <input
                  type="file"
                  required={!editing.id}
                  accept="image/jpeg,image/png,image/webp"
                />
              </label>
            </>
          ) : isShow ? (
            <>
              <label>
                Movie
                <select required name="movie">
                  {movies.map((m) => (
                    <option value={m.id} key={m.id}>
                      {m.title}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Cinema
                <select required name="theatre" defaultValue={venue}>
                  {venues.map((t) => (
                    <option value={t.id} key={t.id}>
                      {t.name}, {t.city}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Screen
                <input type="number" name="screen" min="1" max="50" required />
              </label>
              <label>
                Start time (IST)
                <input type="datetime-local" name="starts" required />
              </label>
              <label>
                Format
                <select name="format">
                  <option>2D</option>
                  <option>3D</option>
                  <option>IMAX 2D</option>
                  <option>4DX</option>
                </select>
              </label>
              <label>
                Classic price (₹)
                <input
                  type="number"
                  min="1"
                  max="10000"
                  name="price"
                  required
                />
              </label>
            </>
          ) : (
            ["name", "city", "address"].map((k) => (
              <label key={k}>
                {k}
                <input required defaultValue={editing[k]} name={k} />
              </label>
            ))
          )}
          <button className="primary" disabled={busy}>
            Save {labels[kind].toLowerCase()}
          </button>
        </form>
      </section>
    );
  return (
    <>
      <div className="toolbar">
        <Search value={q} onChange={Q} placeholder="Filter list" />
        {isShow && (
          <>
            <select
              aria-label="Cinema"
              value={venue}
              onChange={(e) => V(+e.target.value)}
            >
              {venues.map((t) => (
                <option key={t.id} value={t.id}>
                  {t.name}
                </option>
              ))}
            </select>
            <select
              aria-label="Date"
              value={selected || ""}
              onChange={(e) => D(e.target.value)}
            >
              {days.map((d) => (
                <option key={d}>{d}</option>
              ))}
            </select>
          </>
        )}
        <button className="primary" onClick={() => edit({})}>
          <Plus size={17} />
          Add {labels[kind].toLowerCase()}
        </button>
      </div>
      <div className="panel">
        {list.map((x) => (
          <div className="row entry" key={x.id}>
            {film && <Poster small movie={x} />}
            <div className="grow">
              <b>{x.title || x.name}</b>
              <p>
                {isShow
                  ? time(x.starts) +
                    " · Screen " +
                    x.screen +
                    " · " +
                    x.format +
                    " · " +
                    rupees(x.price) +
                    " · " +
                    x.available +
                    " left"
                  : film
                    ? x.language + " · " + x.genre
                    : x.city + " · " + (x.address || "")}
              </p>
            </div>
            {!isShow && (
              <button
                aria-label="Edit"
                className="round"
                onClick={() => edit(x)}
              >
                <Pencil size={15} />
              </button>
            )}
            <button
              disabled={busy}
              aria-label="Remove"
              className="round"
              onClick={() => remove(x)}
            >
              <Trash2 size={15} />
            </button>
          </div>
        ))}
        {isShow && !shows.data ? (
          <State {...shows} />
        ) : (
          !list.length && <p>No records.</p>
        )}
      </div>
    </>
  );
}
