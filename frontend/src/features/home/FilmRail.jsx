"use client";
import { useEffect, useRef, useState } from "react";
import Link from "next/link";
import { ArrowRight, ChevronLeft, ChevronRight } from "lucide-react";
import { Grid } from "@/components/common/Grid";

export default function FilmRail({ title, items, children }) {
  const shelf = useRef(null);
  const [edges, setEdges] = useState({ start: true, end: true });
  useEffect(() => {
    const el = shelf.current;
    if (!el) return;
    function measure() {
      const start = el.scrollLeft < 1;
      const end = el.scrollLeft + el.clientWidth >= el.scrollWidth - 1;
      setEdges((prev) =>
        prev.start === start && prev.end === end ? prev : { start, end },
      );
    }
    const observer = new ResizeObserver(measure);
    observer.observe(el);
    observer.observe(el.firstElementChild);
    el.addEventListener("scroll", measure);
    measure();
    return () => {
      el.removeEventListener("scroll", measure);
      observer.disconnect();
    };
  }, [items.length]);
  const move = (direction) => {
    const el = shelf.current;
    const size =
      el.firstElementChild.getBoundingClientRect().width +
      parseFloat(getComputedStyle(el).columnGap);
    el.scrollBy({
      left:
        direction *
        Math.max(1, Math.floor((el.clientWidth + 24) / size)) *
        size,
      behavior: window.matchMedia("(prefers-reduced-motion: reduce)").matches
        ? "instant"
        : "smooth",
    });
  };
  if (!items.length) return null;
  return (
    <section className="shelf">
      <div className="row shelfTop">
        <h2>{title}</h2>
        {children}
        <div className="row shelfTools">
          {children && (
            <Link className="link row" href="/movies">
              View all <ArrowRight size={16} />
            </Link>
          )}
          {!(edges.start && edges.end) && (
            <div className="row paging">
              <button
                className="round"
                aria-label={"Previous • " + title}
                disabled={edges.start}
                onClick={() => move(-1)}
              >
                <ChevronLeft size={18} />
              </button>
              <button
                className="round"
                aria-label={"Next • " + title}
                disabled={edges.end}
                onClick={() => move(1)}
              >
                <ChevronRight size={18} />
              </button>
            </div>
          )}
        </div>
      </div>
      <Grid movies={items} railRef={shelf} />
    </section>
  );
}
