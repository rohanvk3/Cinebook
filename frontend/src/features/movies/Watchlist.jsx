"use client";
import { useApp } from "@/providers/AppContext";
import { Back } from "@/components/ui/Back";
import { Guard } from "@/components/common/Guard";
import { Grid } from "@/components/common/Grid";
import Link from "next/link";
export default function Saved() {
  const { movies, saved } = useApp();
  return (
    <Guard>
      <Back />
      <h1 className="mb-6">Saved movies</h1>
      {saved.length ? (
        <Grid movies={movies.filter((x) => saved.includes(x.id))} />
      ) : (
        <div className="empty">
          Bookmark movies to find them here.
          <Link className="primary" href="/movies">
            Browse movies
          </Link>
        </div>
      )}
    </Guard>
  );
}
