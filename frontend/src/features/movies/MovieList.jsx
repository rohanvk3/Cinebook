"use client";
import { useState } from "react";
import { unique } from "@/utils/format";
import { Back } from "@/components/ui/Back";
import { Grid } from "@/components/common/Grid";
import { Search } from "@/components/ui/Search";
import { useApp } from "@/providers/AppContext";
export default function Movies() {
  const { local, city } = useApp(),
    [q, Q] = useState(""),
    [lang, L] = useState(""),
    [genre, G] = useState(""),
    [order, S] = useState("Popular");
  const list = local.filter(
    (m) =>
      (!lang || lang === m.language) &&
      (!genre || m.genre.includes(genre)) &&
      (m.title + " " + m.actors + " " + m.director)
        .toLowerCase()
        .includes(q.toLowerCase().trim()),
  );
  list.sort((a, b) => {
    if (order === "Latest releases")
      return (b.released_on || "").localeCompare(a.released_on || "");
    if (order === "Top rated") return b.rating - a.rating;
    if (order === "A–Z") return a.title.localeCompare(b.title);
    return b.ratings - a.ratings;
  });
  return (
    <>
      <Back />
      <h1>Movies in {city}</h1>
      <div className="toolbar">
        <Search
          placeholder="Search titles, cast or director"
          value={q}
          onChange={Q}
        />
        <select
          aria-label="Language"
          value={lang}
          onChange={(e) => L(e.target.value)}
        >
          <option value="">All languages</option>
          {unique(local.map((m) => m.language)).map((x) => (
            <option key={x}>{x}</option>
          ))}
        </select>
        <select
          aria-label="Genre"
          value={genre}
          onChange={(e) => G(e.target.value)}
        >
          <option value="">All genres</option>
          {unique(
            local.flatMap((m) => m.genre.split(",").map((s) => s.trim())),
          ).map((x) => (
            <option key={x}>{x}</option>
          ))}
        </select>
        <select
          aria-label="Sort"
          value={order}
          onChange={(e) => S(e.target.value)}
        >
          <option>Popular</option>
          <option>Latest releases</option>
          <option>Top rated</option>
          <option>A–Z</option>
        </select>
        <button
          className="link"
          onClick={() => {
            Q("");
            L("");
            G("");
            S("Popular");
          }}
        >
          Reset
        </button>
      </div>
      <Grid movies={list} />
    </>
  );
}
