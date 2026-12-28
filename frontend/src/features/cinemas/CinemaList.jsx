"use client";
import { catalogApi } from "@/services/catalog";
import { detailLink } from "@/lib/links";
import { useState } from "react";
import Link from "next/link";
import { Heart, Building2 } from "lucide-react";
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
              <article className="panel savedVenue" key={t.id}>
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
                <Link href={detailLink("cinemas", t.id)}>
                  <div className="between">
                    <Building2 className="red" />
                  </div>
                  <h3 className="mt-4">{t.name}</h3>
                  <p>{t.address || city}</p>
                  <div className="row my-5">
                    {films.slice(0, 5).map((id) => (
                      <Poster key={id} small movie={find(movies, id)} />
                    ))}
                  </div>
                  <b>
                    {films.length} films · {shows.length} shows
                  </b>
                </Link>
              </article>
            );
          })}
        </div>
      )}
      {!list.length && <p>No matching cinemas.</p>}
    </>
  );
}
