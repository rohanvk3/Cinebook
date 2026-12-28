"use client";
import { catalogApi } from "@/services/catalog";
import { useState } from "react";
import CinemaCard from "./CinemaCard";
import { Heart } from "lucide-react";
import { Back } from "@/components/ui/Back";
import { Search } from "@/components/ui/Search";
import { State } from "@/components/ui/State";
import { Poster } from "@/components/common/Poster";
import { useApp } from "@/providers/AppContext";
import { useLoad } from "@/hooks/useLoad";
import { unique, find } from "@/utils/format";

export default function Cinemas() {
  const { me, login, run, busy, city, cinemas, movies } = useApp(),
    [q, Q] = useState(""),
    [only, showOnly] = useState(false);
  const fav = useLoad(me ? catalogApi.favouritesPath : null);
  const req = useLoad(catalogApi.cityShowsPath(city));
  const list = cinemas.filter(
    (t) =>
      (!only || fav.data?.includes(t.id)) &&
      (t.name + " " + t.address).toLowerCase().includes(q.toLowerCase()),
  );
  return (
    <>
      <Back />
      <h1>Cinemas in {city}</h1>
      <div className="toolbar">
        <Search
          value={q}
          onChange={Q}
          placeholder="Search by cinema or neighbourhood"
        />
        <button
          className={only ? "primary" : "btn"}
          onClick={() => (me ? showOnly(!only) : login())}
        >
          <Heart size={16} /> {only ? "Show all" : "Favourites"}
        </button>
      </div>
      {!req.data ? (
        <State {...req} />
      ) : (
        <div className="venues">
          {list.map((t) => {
            const shows = req.data.filter((s) => s.theatre === t.id),
              films = unique(shows.map((s) => s.movie));
            return (
              <CinemaCard
                key={t.id}
                venue={t}
                action={
                  <button
                    className="round"
                    aria-label={"Favourite " + t.name}
                    aria-pressed={fav.data?.includes(t.id) || false}
                    disabled={busy || (!!me && !fav.data)}
                    onClick={() =>
                      me
                        ? run(async () => {
                            await catalogApi.setFavourite(
                              t.id,
                              !fav.data.includes(t.id),
                            );
                            fav.reload();
                          })
                        : login()
                    }
                  >
                    <Heart
                      size={18}
                      fill={fav.data?.includes(t.id) ? "currentColor" : "none"}
                    />
                  </button>
                }
              >
                {films.length > 0 && (
                  <div className="row venuePosters">
                    {films.slice(0, 5).map((id) => (
                      <Poster key={id} small movie={find(movies, id)} />
                    ))}
                  </div>
                )}
                <b>
                  {films.length} films · {shows.length} shows
                </b>
              </CinemaCard>
            );
          })}
        </div>
      )}
      {!list.length && <p>No matching cinemas.</p>}
    </>
  );
}
