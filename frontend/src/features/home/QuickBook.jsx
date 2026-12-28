"use client";
import { catalogApi } from "@/services/catalog";
import { detailLink } from "@/lib/links";
import { useState } from "react";
import { useRouter } from "next/navigation";
import { CalendarDays, ArrowRight, Clapperboard, Clock3 } from "lucide-react";
import { useLoad } from "@/hooks/useLoad";
import { useApp } from "@/providers/AppContext";
import { day, time, rupees, unique } from "@/utils/format";

export default function QuickBook({ featured }) {
  const { city, local } = useApp(),
    router = useRouter();
  const [movie, M] = useState(featured),
    [date, D] = useState(""),
    [slot, S] = useState("");
  const req = useLoad(catalogApi.movieShowsPath(movie, city));
  const available = (req.data || []).filter(
    (x) => x.available > 0 && Date.parse(x.starts) > Date.now(),
  );
  const dates = unique(available.map((x) => day(x.starts)));
  const current = dates.includes(date) ? date : dates[0];
  const shows = available.filter((x) => day(x.starts) === current);
  const picked = shows.find((x) => x.id === +slot);
  return (
    <section className="jump" aria-label="Quick booking">
      <label>
        <Clapperboard size={19} />
        <span>
          Movie
          <select
            aria-label="Quick movie"
            value={movie}
            onChange={(e) => {
              M(e.target.value);
              S("");
              D("");
            }}
          >
            {local.map((m) => (
              <option key={m.id} value={m.id}>
                {m.title}
              </option>
            ))}
          </select>
        </span>
      </label>
      <label>
        <CalendarDays size={19} />
        <span>
          Date
          <select
            aria-label="Quick date"
            value={current || ""}
            disabled={!dates.length}
            onChange={(e) => {
              D(e.target.value);
              S("");
            }}
          >
            {dates.length ? (
              dates.map((d) => <option key={d}>{d}</option>)
            ) : (
              <option>
                {req.error ? "Unavailable" : req.data ? "Sold out" : "Loading…"}
              </option>
            )}
          </select>
        </span>
      </label>
      <label>
        <Clock3 size={19} />
        <span>
          Cinema & time
          <select
            aria-label="Quick show"
            disabled={!shows.length}
            value={picked?.id || ""}
            onChange={(e) => S(e.target.value)}
          >
            <option value="">Choose a showtime</option>
            {shows.map((s) => (
              <option key={s.id} value={s.id}>
                {time(s.starts)} · {s.name} · {s.format} · {rupees(s.price)}
              </option>
            ))}
          </select>
        </span>
      </label>
      <button
        className="primary"
        onClick={() =>
          router.push(
            picked
              ? detailLink("seats", picked.id)
              : detailLink("movies", movie) + "#shows",
          )
        }
      >
        {picked ? "Choose seats" : "View shows"}
        <ArrowRight size={16} />
      </button>
    </section>
  );
}
