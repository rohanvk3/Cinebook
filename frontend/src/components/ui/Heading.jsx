"use client";
import Link from "next/link";
import { ChevronRight } from "lucide-react";

export function Heading({ title, href, children }) {
  return (
    <div className="between sectiontitle">
      <h2>{title}</h2>
      {href ? (
        <Link className="row link" href={href}>
          View all <ChevronRight size={16} />
        </Link>
      ) : (
        children
      )}
    </div>
  );
}
