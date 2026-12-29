"use client";
import { useEffect, useRef, useState } from "react";
import Link from "next/link";
import {
  ChevronLeft,
  ChevronRight,
  Flame,
  Ticket,
  Pause,
  Play,
  ArrowUpRight,
} from "lucide-react";
import { detailLink } from "@/lib/links";
import { Poster } from "@/components/common/Poster";
import { Score } from "@/components/common/Score";
import { useApp } from "@/providers/AppContext";
import { runtime } from "@/utils/format";
import QuickBook from "./QuickBook";

const SLIDE_MS = 6000;

export default function Spotlight({ films }) {
  const { modal } = useApp();
  const stage = useRef(null);
  const [page, turn] = useState(0);
  const [quickMovie, setQuickMovie] = useState(films[0].id);
  const [failed, setFailed] = useState(null);
  const [paused, pause] = useState(true);
  const [reading, setReading] = useState(false);
  const [visible, setVisible] = useState(false);
  const index = page % films.length;
  const movie = films[index];
  const playing = films.length > 1 && visible && !paused && !reading && !modal;

  useEffect(() => {
    const motion = window.matchMedia("(prefers-reduced-motion: reduce)");
    const preferMotion = () => pause(motion.matches);
    preferMotion();
    motion.addEventListener("change", preferMotion);
    let onScreen = false;
    const check = () => setVisible(onScreen && !document.hidden);
    const observer = new IntersectionObserver(([entry]) => {
      onScreen = entry.isIntersecting;
      check();
    });
    observer.observe(stage.current);
    document.addEventListener("visibilitychange", check);
    return () => {
      motion.removeEventListener("change", preferMotion);
      observer.disconnect();
      document.removeEventListener("visibilitychange", check);
    };
  }, []);

  useEffect(() => {
    if (!playing) return;
    const timer = setTimeout(() => turn((index + 1) % films.length), SLIDE_MS);
    return () => clearTimeout(timer);
  }, [playing, index, films.length]);

  function select(next) {
    turn(next);
    // Only deliberate slide changes should reset the quick-booking form.
    setQuickMovie(films[next].id);
  }
  const banner = failed === movie.backdrop ? null : movie.backdrop;
  const details = detailLink("movies", movie.id);
  return (
    <>
      <section
        ref={stage}
        className="feature marquee"
        aria-label="Featured movies"
        aria-roledescription="carousel"
        style={{ "--slide-time": SLIDE_MS + "ms" }}
        data-playing={playing}
      >
        <div
          key={movie.id}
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
          <div
            className="heroCopy"
            key={movie.id}
            aria-live={playing ? "off" : "polite"}
            onFocus={() => setReading(true)}
            onBlur={(e) => setReading(e.currentTarget.matches(":hover"))}
            onMouseEnter={() => setReading(true)}
            onMouseLeave={(e) =>
              setReading(e.currentTarget.contains(document.activeElement))
            }
          >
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
                onClick={() =>
                  select((index + films.length - 1) % films.length)
                }
              >
                <ChevronLeft size={18} />
              </button>
              {films.map((film, i) => (
                <button
                  key={film.id}
                  aria-label={"Feature " + film.title}
                  className="preview"
                  aria-pressed={i === index}
                  onClick={() => select(i)}
                >
                  <Poster movie={film} />
                </button>
              ))}
              <button
                className="glass round"
                aria-label="Next film"
                onClick={() => select((index + 1) % films.length)}
              >
                <ChevronRight size={18} />
              </button>
              <button
                className="glass round"
                aria-label={paused ? "Play slideshow" : "Pause slideshow"}
                onClick={() => pause(!paused)}
              >
                {paused ? <Play size={15} /> : <Pause size={15} />}
              </button>
            </div>
          )}
        </div>
      </section>
      <QuickBook key={quickMovie} featured={quickMovie} />
    </>
  );
}
