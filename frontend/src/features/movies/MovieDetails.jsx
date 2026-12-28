"use client";
import { catalogApi } from "@/services/catalog";
import { useDetailId } from "@/hooks/useDetailId";
import { useEffect } from "react";
import { Ticket, Share2 } from "lucide-react";
import Cast from "./Cast";
import Schedule from "@/features/cinemas/Schedule";
import { useApp } from "@/providers/AppContext";
import { Back } from "@/components/ui/Back";
import { Poster } from "@/components/common/Poster";
import { Save } from "@/components/common/Save";
import { Credits } from "@/components/common/Credits";
import { Score } from "@/components/common/Score";
import { State } from "@/components/ui/State";
import { useLoad } from "@/hooks/useLoad";
import { find, runtime, day } from "@/utils/format";

export default function Details() {
  const { movies, me, run, busy, login, refresh, notify, city } = useApp(),
    m = find(movies, useDetailId());
  const req = useLoad(m && catalogApi.reviewsPath(m.id));
  useEffect(() => {
    if (location.hash === "#shows") {
      let i = setInterval(() => {
        const s = document.getElementById("shows");
        if (s) {
          s.scrollIntoView();
          clearInterval(i);
        }
      }, 100);
      return () => clearInterval(i);
    }
  }, []);
  if (!m) return <State error="Film not found" />;
  function review(e) {
    e.preventDefault();
    const form = e.currentTarget;
    run(async () => {
      await catalogApi.review(m.id, Object.fromEntries(new FormData(form)));
      form.reset();
      req.reload();
      await refresh();
      notify("Review published");
    });
  }
  return (
    <>
      <Back href="/movies">All movies</Back>
      <section className="filmhead cinemaHero">
        <Poster movie={m} />
        <div>
          <div className="row">
            <Score movie={m} />
            {m.ratings > 0 && (
              <p>{Number(m.ratings).toLocaleString("en-IN")} ratings</p>
            )}
          </div>
          <h1>{m.title}</h1>
          <b>
            {m.certificate} · {m.language} · {runtime(m.minutes)} · {m.genre}
          </b>
          {m.released_on && (
            <p className="mt-2">Released {day(m.released_on)}</p>
          )}
          <p className="my-4 max-w-2xl">{m.story}</p>
          {m.director && (
            <p>
              <b>Directed by </b>
              {m.director}
            </p>
          )}

          <div className="row mt-5 flex-wrap">
            <a className="primary" href="#shows">
              <Ticket size={17} />
              Showtimes
            </a>
            {m.trailer && (
              <a
                className="btn"
                target="_blank"
                rel="noopener noreferrer"
                href={"https://www.youtube.com/watch?v=" + m.trailer}
              >
                Watch trailer ↗
              </a>
            )}
            <Save movie={m} />
            <button
              className="round"
              aria-label="Copy link"
              onClick={() =>
                run(async () => {
                  await navigator.clipboard.writeText(
                    location.origin + location.pathname + location.search,
                  );
                  notify("Movie link copied");
                })
              }
            >
              <Share2 size={17} />
            </button>
          </div>
        </div>
      </section>
      <Cast movie={m} />
      {m.tmdb_id && <Credits />}
      <Schedule key={city} movie={m} />
      <div className="sectiontitle">
        <h2>Audience reviews</h2>
      </div>
      <div className="split">
        <div>
          {req.data ? (
            req.data.length ? (
              req.data.map((r, i) => (
                <div key={i} className="panel mb-3">
                  <b>
                    {r.name} · {r.score}/10
                  </b>
                  <small className="ml-3">{day(r.posted)}</small>
                  <p className="mt-2 break-words">{r.body}</p>
                </div>
              ))
            ) : (
              <p>Be the first to write a review.</p>
            )
          ) : (
            <State {...req} />
          )}
        </div>
        {me ? (
          <form className="panel" onSubmit={review}>
            <h3>Rate this movie</h3>
            <label>
              Score
              <select name="score" defaultValue={8}>
                {Array.from({ length: 10 }, (_, i) => (
                  <option value={10 - i} key={i}>
                    {10 - i}/10
                  </option>
                ))}
              </select>
            </label>
            <textarea
              name="body"
              aria-label="Review"
              required
              maxLength={500}
              placeholder="What did you think?"
            />
            <button disabled={busy} className="primary">
              Publish or update review
            </button>
          </form>
        ) : (
          <button className="btn" onClick={login}>
            Sign in to review
          </button>
        )}
      </div>
    </>
  );
}
