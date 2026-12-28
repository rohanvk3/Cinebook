"use client";
import { detailLink } from "@/lib/links";
import Link from "next/link";
import { Popcorn } from "lucide-react";
import { Poster } from "./Poster";
import { Score } from "./Score";
import { Save } from "./Save";

export function Grid({ movies, railRef }) {
  return movies.length ? (
    <div className="filmgrid" ref={railRef}>
      {movies.map((m) => (
        <article key={m.id} className="card">
          <Link href={detailLink("movies", m.id)}>
            <div className="relative">
              <Poster movie={m} />
              <div className="ribbon">
                <Score movie={m} />
                <span>{m.certificate}</span>
              </div>
            </div>
            <h3>{m.title}</h3>
            <p>
              {m.language} · {m.genre.split(",")[0]}
            </p>
          </Link>
          <Save movie={m} />
        </article>
      ))}
    </div>
  ) : (
    <div className="empty">
      <Popcorn />
      No movies match your selection.
    </div>
  );
}
