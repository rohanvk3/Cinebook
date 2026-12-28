import { useState } from "react";
import { useApp } from "@/providers/AppContext";
import { Search } from "@/components/ui/Search";
import { Poster } from "@/components/common/Poster";
import CinemaPhoto from "@/features/cinemas/CinemaPhoto";
import Link from "next/link";
import { detailLink } from "@/lib/links";

export default function CatalogSearch() {
  const { city, local, cinemas, open } = useApp();
  const [query, setQuery] = useState("");
  const matches = (value) =>
    value.toLowerCase().includes(query.trim().toLowerCase());
  return (
    <>
      <h2>Search {city}</h2>
      <Search
        value={query}
        onChange={setQuery}
        placeholder="Movie, language or cinema"
      />
      {[
        ...cinemas.filter((t) => matches(t.name)),
        ...local.filter((m) => matches(m.title + " " + m.language)),
      ].map((x) => (
        <Link
          className="row hit"
          href={detailLink(x.title ? "movies" : "cinemas", x.id)}
          key={(x.title ? "m" : "c") + x.id}
          onClick={() => open("")}
        >
          {x.title ? (
            <Poster movie={x} small />
          ) : (
            <CinemaPhoto id={x.id} thumbnail />
          )}
          {x.title || x.name}
          <small>{x.language || x.city}</small>
        </Link>
      ))}
      {!cinemas.some((t) => matches(t.name)) &&
        !local.some((m) => matches(m.title + " " + m.language)) && (
          <p>No matches in {city}.</p>
        )}
    </>
  );
}
