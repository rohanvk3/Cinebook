"use client";
import { bookingApi } from "@/services/booking";
import { detailLink } from "@/lib/links";
import { useState, useRef } from "react";
import Link from "next/link";
import {
  ChevronRight,
  ChevronLeft,
  Ticket,
  ArrowUpRight,
  Building2,
  Flame,
  Copy,
  BadgePercent,
  Play,
  ArrowRight,
} from "lucide-react";
import { Grid } from "@/components/common/Grid";
import { Score } from "@/components/common/Score";
import { Heading } from "@/components/ui/Heading";
import { Poster } from "@/components/common/Poster";
import { Credits } from "@/components/common/Credits";
import { useApp } from "@/providers/AppContext";
import { runtime, unique } from "@/utils/format";
import { useLoad } from "@/hooks/useLoad";
import QuickBook from "./QuickBook";
import { recommend } from "./recommend.mjs";

function Spotlight({ films }) {
  const [page, turn] = useState(0);
  const index = page % films.length,
    movie = films[index];
  const [failed, setFailed] = useState(null);
  const banner = failed === movie.backdrop ? null : movie.backdrop;
  const details = detailLink("movies", movie.id);
  return (
    <>
      <section className="feature marquee" aria-label="Featured movies">
        <div
          className={banner ? "wallImage landscape" : "wallImage"}
          aria-hidden="true"
        >
          {banner ? (
            <img
              key={banner}
              src={banner}
              data-screen={movie.sample_screen}
              alt=""
              fetchPriority="high"
              referrerPolicy="no-referrer"
              onError={() => setFailed(banner)}
            />
          ) : (
            <Poster movie={movie} />
          )}
        </div>
        <div className="wrap stage">
          <div className="heroCopy" key={movie.id} aria-live="polite">
            <div className="row kicker">
              <Flame size={15} fill="currentColor" /> In the spotlight
            </div>
            <Link href={details}>
              <h1 className={movie.title.length > 13 ? "long" : ""}>
                {movie.title}
              </h1>
            </Link>
            <div className="meta row flex-wrap">
              <Score movie={movie} />
              <span>{movie.language}</span>
              <span>{runtime(movie.minutes)}</span>
              <span className="cert">{movie.certificate}</span>
            </div>
            <p>{movie.story}</p>
            <div className="row actions">
              <Link className="primary" href={details + "#shows"}>
                <Ticket size={18} /> Book tickets
              </Link>
              {movie.trailer ? (
                <a
                  href={"https://www.youtube.com/watch?v=" + movie.trailer}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="glass btn"
                >
                  <Play size={15} />
                  Trailer
                </a>
              ) : (
                <Link className="glass btn" href={details}>
                  Details <ArrowUpRight size={16} />
                </Link>
              )}
            </div>
          </div>
          {films.length > 1 && (
            <div className="row previews">
              <button
                className="glass round"
                aria-label="Previous film"
                onClick={() => turn((index + films.length - 1) % films.length)}
              >
                <ChevronLeft size={18} />
              </button>
              {films.map((film, i) => (
                <button
                  key={film.id}
                  aria-label={"Feature " + film.title}
                  className="preview"
                  aria-pressed={i === index}
                  onClick={() => turn(i)}
                >
                  <Poster movie={film} />
                </button>
              ))}
              <button
                className="glass round"
                aria-label="Next film"
                onClick={() => turn((index + 1) % films.length)}
              >
                <ChevronRight size={18} />
              </button>
            </div>
          )}
        </div>
      </section>
      <QuickBook key={movie.id} featured={movie.id} />
    </>
  );
}
function FilmRail({ title, items, children }) {
  const shelf = useRef(null);
  const move = (direction) => {
    const el = shelf.current;
    const size =
      el.firstElementChild.getBoundingClientRect().width +
      parseFloat(getComputedStyle(el).columnGap);
    el.scrollBy({
      left:
        direction *
        Math.max(1, Math.floor((el.clientWidth + 24) / size)) *
        size,
      behavior: "smooth",
    });
  };
  if (!items.length) return null;
  return (
    <section className="shelf">
      <div className="row shelfTop">
        <h2>{title}</h2>
        {children}
        <div className="row shelfTools">
          {children && (
            <Link className="link row" href="/movies">
              View all <ArrowRight size={16} />
            </Link>
          )}
          {items.length > 1 && (
            <div className={"row paging " + (items.length <= 5 ? "short" : "")}>
              <button
                className="round"
                aria-label={"Previous • " + title}
                onClick={() => move(-1)}
              >
                <ChevronLeft size={18} />
              </button>
              <button
                className="round"
                aria-label={"Next • " + title}
                onClick={() => move(1)}
              >
                <ChevronRight size={18} />
              </button>
            </div>
          )}
        </div>
      </div>
      <Grid movies={items} railRef={shelf} />
    </section>
  );
}

export default function Home() {
  const { local, city, changeCity, cinemas, movies, me, saved, notify } =
    useApp();
  const [lang, choose] = useState("All");
  const history = useLoad(me ? bookingApi.historyPath : null);
  const languages = ["All", ...unique(local.map((m) => m.language))];
  const picked = languages.includes(lang) ? lang : "All";
  const list = local.filter((m) => picked === "All" || picked === m.language);
  const picks = recommend(local, movies, saved, history.data);
  const personal =
    saved.length || history.data?.some((t) => t.confirmed && !t.cancelled);
  const imports = movies
    .filter((m) => m.tmdb_id && !local.includes(m))
    .reverse();
  const featured = local.slice(0, 4);
  return (
    <>
      {featured.length ? (
        <Spotlight films={featured} key={city} />
      ) : (
        <div className="empty">
          No screenings in {city} yet.
          <button className="link" onClick={changeCity}>
            Change city
          </button>
        </div>
      )}
      <FilmRail items={list} key={picked + city} title="Now showing">
        <div className="row filters">
          {languages.map((l) => (
            <button
              key={l}
              aria-pressed={picked === l}
              className={picked === l ? "selected" : ""}
              onClick={() => choose(l)}
            >
              {l}
            </button>
          ))}
        </div>
      </FilmRail>
      {local.length > 0 && (
        <section className="coupon row">
          <BadgePercent size={33} />
          <div>
            <h3>Get 10% off movie tickets</h3>
            <p>Save up to ₹100 on your seats at checkout.</p>
          </div>
          <button
            onClick={async () => {
              try {
                await navigator.clipboard.writeText("CINE10");
                notify("CINE10 copied. Apply it at checkout.");
              } catch {
                notify("Use CINE10 at checkout");
              }
            }}
          >
            CINE10 <Copy size={15} />
          </button>
        </section>
      )}
      <FilmRail
        title={personal ? "Picked for you" : "Top rated in " + city}
        items={picks.slice(0, 5)}
      />
      {cinemas.length > 0 && (
        <>
          <Heading title={"Cinemas in " + city} href="/cinemas" />
          <div className="venues">
            {cinemas.slice(0, 3).map((t) => (
              <Link
                key={t.id}
                className="panel venue row"
                href={detailLink("cinemas", t.id)}
              >
                <Building2 />
                <div>
                  <h3>{t.name}</h3>
                  <p>{t.address || t.city}</p>
                </div>
                <ChevronRight className="ml-auto" />
              </Link>
            ))}
          </div>
        </>
      )}
      {imports.length > 0 && (
        <>
          <FilmRail
            title="Explore films from TMDB"
            items={imports.slice(0, 20)}
          />
          <p className="mt-3">No local shows scheduled for these films yet.</p>
        </>
      )}
      {movies.some((m) => m.tmdb_id) && <Credits />}
    </>
  );
}
