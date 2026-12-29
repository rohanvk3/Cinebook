"use client";
import { useState } from "react";
import { BadgePercent, Copy } from "lucide-react";
import { bookingApi } from "@/services/booking";
import { Heading } from "@/components/ui/Heading";
import CinemaCard from "@/features/cinemas/CinemaCard";
import { Credits } from "@/components/common/Credits";
import { useApp } from "@/providers/AppContext";
import { unique } from "@/utils/format";
import { useLoad } from "@/hooks/useLoad";
import FilmRail from "./FilmRail";
import Spotlight from "./Spotlight";
import { recommend } from "./recommend.mjs";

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
              <CinemaCard key={t.id} venue={t} />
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
