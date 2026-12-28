// Reuse the same illustrative photo for a venue across all views.
const photos = ["crimson", "galleria", "indigo", "recliners", "lobby", "emerald"];

export default function CinemaPhoto({ id, thumbnail = false }) {
  const photo = photos[(id - 1) % photos.length] ?? photos[0];
  return (
    <img
      className={thumbnail ? "cinemaPhoto thumbnail" : "cinemaPhoto"}
      src={`/venues/${photo}.webp`}
      alt=""
      width={620}
      height={410}
      loading="lazy"
      decoding="async"
    />
  );
}
