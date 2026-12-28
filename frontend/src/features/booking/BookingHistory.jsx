"use client";
import { bookingApi } from "@/services/booking";
import { detailLink } from "@/lib/links";
import Refunds from "@/features/payments/Refunds";
import { useState, useEffect } from "react";
import { useApp } from "@/providers/AppContext";
import { Guard } from "@/components/common/Guard";
import { Back } from "@/components/ui/Back";
import { State } from "@/components/ui/State";
import { Poster } from "@/components/common/Poster";
import { useLoad } from "@/hooks/useLoad";
import { find, when, status, rupees } from "@/utils/format";
import Link from "next/link";
import { ChevronRight } from "lucide-react";

export default function Tickets() {
  return (
    <Guard>
      <History />
    </Guard>
  );
}
function History() {
  const { movies } = useApp(),
    [tab, T] = useState("All"),
    [query, search] = useState(""),
    [term, apply] = useState(""),
    [page, setPage] = useState(0);
  useEffect(() => {
    const timer = setTimeout(() => {
      setPage(0);
      apply(query.trim());
    }, 250);
    return () => clearTimeout(timer);
  }, [query]);
  const req = useLoad(
    tab === "Refunds" ? null : bookingApi.pagePath(page, tab, term),
  );
  const rows = req.data?.items || [];
  return (
    <>
      <Back />
      <h1>My bookings</h1>
      <div className="row filters my-6 flex-wrap">
        {[
          "All",
          "On hold",
          "Confirmed",
          "Checked in",
          "Past",
          "Cancelled",
          "Refunds",
        ].map((k) => (
          <button
            className={k === tab ? "selected" : ""}
            key={k}
            onClick={() => {
              T(k);
              setPage(0);
            }}
          >
            {k}
          </button>
        ))}
      </div>
      {tab !== "Refunds" && (
        <input
          type="search"
          maxLength={100}
          aria-label="Search bookings"
          className="mb-4"
          placeholder="Find by film, cinema, city or booking ID"
          value={query}
          onChange={(e) => search(e.target.value)}
        />
      )}
      {tab === "Refunds" ? (
        <Refunds />
      ) : !req.data ? (
        <State {...req} />
      ) : rows.length ? (
        rows.map((t) => (
          <Link
            className="panel booking row"
            key={t.id}
            href={detailLink("tickets", t.id)}
          >
            <Poster movie={find(movies, t.movie) || t} small />
            <div className="grow">
              <h3>{t.title}</h3>
              <p>
                {when(t.starts)} · {t.name}
              </p>
              <p>Seats {t.seats}</p>
            </div>
            <div className="text-right">
              <b>{status(t)}</b>
              <p>{rupees(t.total)}</p>
            </div>
            <ChevronRight size={17} />
          </Link>
        ))
      ) : (
        <div className="empty">
          {term || tab !== "All"
            ? "No matching bookings."
            : "No bookings here yet."}
          <Link className="primary" href="/movies">
            Find a movie
          </Link>
        </div>
      )}
      {tab !== "Refunds" && (page > 0 || req.data?.hasMore) && (
        <nav aria-label="Booking pages" className="between mt-5">
          <button
            className="btn"
            disabled={!page || !req.data}
            onClick={() => setPage(page - 1)}
          >
            Previous
          </button>
          <small>Page {page + 1}</small>
          <button
            className="btn"
            disabled={!req.data?.hasMore}
            onClick={() => setPage(page + 1)}
          >
            Next
          </button>
        </nav>
      )}
    </>
  );
}
