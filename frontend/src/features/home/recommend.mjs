// Only local, bookable titles are eligible. A shared genre outweighs language.
export function recommend(local, library, saved, history = []) {
  const known = new Set([
    ...saved,
    ...history.filter((t) => t.confirmed && !t.cancelled).map((t) => t.movie),
  ]);
  const seeds = library.filter((f) => known.has(f.id));
  const genres = (m) =>
    m.genre
      .split(",")
      .map((s) => s.trim().toLowerCase())
      .filter(Boolean);
  function affinity(m) {
    const tags = genres(m);
    return seeds.reduce(
      (points, ref) =>
        points +
        3 * genres(ref).filter((g) => tags.includes(g)).length +
        Number(m.language === ref.language),
      0,
    );
  }
  return local
    .filter((m) => !known.has(m.id))
    .map((m) => ({ m, score: affinity(m) }))
    .sort(
      (a, b) => b.score - a.score || b.m.rating - a.m.rating || a.m.id - b.m.id,
    )
    .map((x) => x.m);
}
