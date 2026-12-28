import { useState } from "react";

function Portrait({ name, src }) {
  const [failed, setFailed] = useState(false);
  if (!src || failed) {
    return (
      <span>
        {name
          .split(/\s+/)
          .slice(0, 2)
          .map((p) => p[0])
          .join("")}
      </span>
    );
  }
  return (
    <img
      loading="lazy"
      alt={name}
      src={src}
      referrerPolicy="no-referrer"
      onError={() => setFailed(true)}
    />
  );
}

export default function Cast({ movie }) {
  if (!movie.actors || movie.actors === "Unlisted") return null;
  const images = JSON.parse(movie.portraits || "{}");
  return (
    <section className="castLine">
      <h3>Cast</h3>
      <div>
        {movie.actors
          .split(",")
          .slice(0, 12)
          .map((person, i) => {
            const name = person.trim();
            const src = Object.hasOwn(images, name) ? images[name] : null;
            return (
              <article key={i}>
                <Portrait name={name} src={src} key={src || name} />
                <b>{name}</b>
              </article>
            );
          })}
      </div>
    </section>
  );
}
