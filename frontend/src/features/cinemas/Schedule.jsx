"use client";
import { catalogApi } from "@/services/catalog";
import { detailLink } from "@/lib/links";
import { useState } from "react";
import MapLink from "./MapLink";
import CinemaPhoto from "./CinemaPhoto";
import Link from "next/link";
import { Accessibility } from "lucide-react";
import { date, day, time, unique, rupees, find } from "@/utils/format";
import { useApp } from "@/providers/AppContext";
import { State } from "@/components/ui/State";
import { Poster } from "@/components/common/Poster";
import { useLoad } from "@/hooks/useLoad";

export default function Schedule({ movie, theatre }) {
  const { movies, city, changeCity } = useApp();
  const req = useLoad(
    movie
      ? catalogApi.movieShowsPath(movie.id, city)
      : catalogApi.cinemaShowsPath(theatre.id),
  );
  const [selected, D] = useState(""),
    [format, F] = useState(""),
    [slot, T] = useState(""),
    [price, P] = useState(""),
    [accessible, setAccessible] = useState(false);
  if (!req.data) return <State {...req} />;
  const days = unique(req.data.map((s) => day(s.starts))),
    active = days.includes(selected) ? selected : days[0];
  const matches = req.data.filter(
    (s) =>
      day(s.starts) === active &&
      (!accessible || s.wheelchair_available > 0) &&
      (!format || s.format === format) &&
      (!slot ||
        Math.floor(
          +date(s.starts, { hour: "2-digit", hourCycle: "h23" }) / 6,
        ) === Number(slot)) &&
      (!price || s.price <= Number(price)),
  );
  const key = movie ? "theatre" : "movie";
  return (
    <section id="shows">
      <div className="sectiontitle between">
        <h2>{movie ? "Showtimes in " + city : "Showtimes"}</h2>
        {movie && (
          <button className="link" onClick={changeCity}>
            Change city
          </button>
        )}
      </div>
      {days.length ? (
        <>
          <div className="row days">
            {days.map((d) => {
              const s = req.data.find((x) => day(x.starts) === d).starts;
              return (
                <button
                  key={d}
                  onClick={() => D(d)}
                  className={d === active ? "selected" : ""}
                >
                  {date(s, { weekday: "short" })}
                  <strong>{date(s, { day: "numeric" })}</strong>
                  {date(s, { month: "short" })}
                </button>
              );
            })}
          </div>
          <div className="toolbar">
            <select
              value={format}
              aria-label="Format"
              onChange={(e) => F(e.target.value)}
            >
              <option value="">All formats</option>
              {unique(req.data.map((s) => s.format)).map((f) => (
                <option key={f}>{f}</option>
              ))}
            </select>
            <select
              value={slot}
              aria-label="Time"
              onChange={(e) => T(e.target.value)}
            >
              <option value="">All times</option>
              <option value="0">Before 6 am</option>
              <option value="1">Morning</option>
              <option value="2">Afternoon</option>
              <option value="3">Evening</option>
            </select>
            <select
              value={price}
              aria-label="Price"
              onChange={(e) => P(e.target.value)}
            >
              <option value="">Any price</option>
              {[150, 200, 250, 300].map((x) => (
                <option key={x} value={x}>
                  From ₹{x} or less
                </option>
              ))}
            </select>
            <button
              className="btn wheelchairFilter"
              aria-pressed={accessible}
              onClick={() => setAccessible(!accessible)}
            >
              <Accessibility size={16} /> Wheelchair spaces
            </button>
            <button
              className="link"
              onClick={() => {
                F("");
                T("");
                P("");
                setAccessible(false);
              }}
            >
              Reset
            </button>
          </div>
          {unique(matches.map((s) => s[key])).map((id) => {
            const group = matches.filter((s) => s[key] === id),
              first = group[0];
            return (
              <div className="panel showrow" key={id}>
                <div>
                  <Link
                    className="row"
                    href={detailLink(movie ? "cinemas" : "movies", id)}
                  >
                    {movie ? (
                      <CinemaPhoto id={id} thumbnail />
                    ) : (
                      <Poster small movie={find(movies, id)} />
                    )}
                    <div>
                      <h3>{movie ? first.name : first.title}</h3>
                      <p>
                        {movie
                          ? first.address
                          : first.language + " · " + first.certificate}
                      </p>
                    </div>
                  </Link>
                  {movie && <MapLink venue={first} />}
                </div>
                <div className="times">
                  {group.map((s) =>
                    s.available ? (
                      <Link
                        key={s.id}
                        href={detailLink("seats", s.id)}
                        className={s.available < 15 ? "low" : ""}
                      >
                        <b>{time(s.starts)}</b>
                        <small>
                          {s.format} · {rupees(s.price)}+
                        </small>
                        <small>
                          Screen {s.screen} · {s.available} left
                        </small>
                        {accessible && (
                          <small>
                            {s.wheelchair_available} wheelchair{" "}
                            {s.wheelchair_available === 1 ? "space" : "spaces"}
                          </small>
                        )}
                      </Link>
                    ) : (
                      <span key={s.id}>{time(s.starts)} · Sold out</span>
                    ),
                  )}
                </div>
              </div>
            );
          })}
          {!matches.length && <p>No screenings match these filters.</p>}
        </>
      ) : (
        <p>No upcoming screenings here.</p>
      )}
    </section>
  );
}
