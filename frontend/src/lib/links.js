// Full Next.js installations keep their original paths. A static deployment
// has one exported detail page per resource, with IDs resolved at run time.
export const exported = process.env.NEXT_PUBLIC_CINEBOOK_EXPORT === "1";

export function detailLink(section, id) {
  return (
    "/" + section + "/" + (exported ? "open?id=" : "") + encodeURIComponent(id)
  );
}
