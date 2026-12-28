import Link from "next/link";
import { ChevronRight } from "lucide-react";
import { detailLink } from "@/lib/links";
import CinemaPhoto from "./CinemaPhoto";

export default function CinemaCard({ venue, action, children }) {
  return (
    <article className="panel venue">
      <Link href={detailLink("cinemas", venue.id)}>
        <CinemaPhoto id={venue.id} />
        <div className="venueInfo">
          <div className="between">
            <div>
              <h3>{venue.name}</h3>
              <p>{venue.address || venue.city}</p>
            </div>
            <ChevronRight size={20} aria-hidden="true" />
          </div>
          {children}
        </div>
      </Link>
      {action}
    </article>
  );
}
