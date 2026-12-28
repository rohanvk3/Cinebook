export function Skeleton() {
  return (
    <section
      role="status"
      aria-label="Finding movies near you"
      className="placeholders"
    >
      <div />
      <b />
      <div>
        {Array.from({ length: 5 }, (_, i) => (
          <i key={i} />
        ))}
      </div>
    </section>
  );
}
