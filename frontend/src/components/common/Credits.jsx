"use client";

export function Credits() {
  return (
    <div className="mt-5 flex flex-wrap items-center gap-3">
      <a
        href="https://www.themoviedb.org/"
        target="_blank"
        rel="noopener noreferrer"
      >
        <img width={85} src="/tmdb.svg" alt="TMDB" />
      </a>
      <small>
        This product uses the TMDB API but is not endorsed or certified by TMDB.
      </small>
    </div>
  );
}
