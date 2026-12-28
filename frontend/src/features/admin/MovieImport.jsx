import { tmdbApi } from "@/services/admin";
import FilmSync from "./FilmSync";
import { useState } from "react";
import { useApp } from "@/providers/AppContext";
import { Action } from "@/components/ui/Progress";
import { Credits } from "@/components/common/Credits";

export default function Import() {
  const { movies, refresh, run, busy, notify } = useApp();
  const [list, setList] = useState(null);
  function search(e) {
    e.preventDefault();
    const q = e.currentTarget.elements.q.value.trim();
    if (q)
      run("tmdb", async () => {
        setList(null);
        setList(await tmdbApi.search(q));
      });
  }
  function add(id) {
    run("import-" + id, async () => {
      const m = await tmdbApi.add(id);
      await refresh();
      notify(
        m.title + " added. Review the certificate in Movies, then add a show.",
      );
    });
  }
  return (
    <>
      <section className="panel">
        <h2>Import from TMDB</h2>
        <p>
          Find a real film by title. Check the runtime and local certificate in
          Movies before scheduling a show.
        </p>
        <form className="row my-4" onSubmit={search}>
          <input
            aria-label="Film title"
            name="q"
            placeholder="Search by movie title"
            required
            maxLength={100}
          />
          <Action task="tmdb" progress="Searching…" className="primary">
            Search
          </Action>
        </form>
        {list?.length === 0 && <p>No films found. Try another title.</p>}
        {list?.map((m) => {
          const imported = movies.some((x) => x.tmdb_id === m.id);
          const found = movies.some(
            (x) => x.tmdb_id === m.id || x.title === m.title,
          );
          return (
            <div key={m.id} className="row hit">
              {m.poster && (
                <img
                  width={52}
                  height={78}
                  src={m.poster}
                  loading="lazy"
                  alt=""
                  className="rounded-lg"
                />
              )}
              <div className="flex-1">
                <b>{m.title}</b>
                <p>{m.release || "Date unavailable"}</p>
              </div>
              <Action
                task={"import-" + m.id}
                progress="Importing…"
                className="btn"
                disabled={busy || (found && !imported)}
                onClick={() =>
                  imported
                    ? run("import-" + m.id, async () => {
                        await tmdbApi.refreshCast(m.id);
                        await refresh();
                        notify("Cast images refreshed where available.");
                      })
                    : add(m.id)
                }
              >
                {imported
                  ? "Refresh cast photos"
                  : found
                    ? "In library"
                    : "Import"}
              </Action>
            </div>
          );
        })}
        <Credits />
      </section>
      <FilmSync />
    </>
  );
}
