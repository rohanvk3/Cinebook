"use client";

export function Poster({ movie: m, small = false }) {
  const i = (m.art - 1) % 6;
  return (
    <div
      role="img"
      aria-label={m.title + " poster"}
      className={small ? "poster mini" : "poster"}
    >
      {m.poster || m.tmdb_id || m.sample_screen ? (
        <div className="posterImage">
          <span>{m.title}</span>
          {m.poster && (
            <img
              key={m.poster}
              src={m.poster}
              alt=""
              loading={small ? "lazy" : undefined}
              referrerPolicy="no-referrer"
              onError={(event) => {
                event.currentTarget.hidden = true;
              }}
            />
          )}
        </div>
      ) : (
        <div
          style={{
            backgroundImage:
              "url(/" + (m.art <= 6 ? "first" : "second") + ".png)",
            backgroundPosition: (i % 3) * 50 + "% " + (i > 2 ? 100 : 0) + "%",
          }}
        />
      )}
    </div>
  );
}
