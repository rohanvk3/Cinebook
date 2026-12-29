"use client";
import { useRef } from "react";
import { QRCodeCanvas } from "qrcode.react";
import MapLink from "@/features/cinemas/MapLink";
import { Copy, Download, Ticket } from "lucide-react";
import { Poster } from "@/components/common/Poster";
import { useApp } from "@/providers/AppContext";
import { find, date, time, status } from "@/utils/format";
import { kindAt, seatKinds } from "@/utils/seatPlan.mjs";
import styles from "./Ticket.module.css";

function EntryCode({ ticket }) {
  const { run, notify } = useApp();
  const canvas = useRef(null);
  const { id, cancelled } = ticket;
  const state = status(ticket);
  function saveQr() {
    const link = document.createElement("a");
    link.href = canvas.current.toDataURL("image/png");
    link.download = "CineBook-QR-" + id + ".png";
    link.click();
  }
  return (
    <div className={styles.stub}>
      {!cancelled && (
        <QRCodeCanvas
          ref={canvas}
          size={426}
          style={{ width: 142, height: 142, maxWidth: "100%" }}
          value={id}
          title="Ticket QR code"
          level="M"
          marginSize={4}
        />
      )}
      <div>
        <h3>{state === "Confirmed" ? "Show this QR at entry" : state}</h3>
        <p className={styles.id}>Booking ID · {id}</p>
        <div className={styles.links}>
          {!cancelled && (
            <button className="link" onClick={saveQr}>
              <Download size={15} /> Save QR
            </button>
          )}
          <button
            className="link"
            aria-label="Copy booking ID"
            onClick={() =>
              run("Copying booking ID…", async () => {
                await navigator.clipboard.writeText(id);
                notify("Booking ID copied");
              })
            }
          >
            <Copy size={15} /> Copy ID
          </button>
        </div>
      </div>
    </div>
  );
}

export default function TicketCard({ ticket }) {
  const { movies } = useApp();
  const seats = ticket.seats.split(/,\s*/);
  return (
    <section className={"panel paper " + styles.pass}>
      <div className={styles.film}>
        <Poster small movie={find(movies, ticket.movie) || ticket} />
        <div>
          <span className={styles.tag}>
            <Ticket size={15} />{" "}
            {ticket.confirmed && !ticket.cancelled
              ? "CineBook · E-ticket"
              : "CineBook"}
          </span>
          <h2>{ticket.title}</h2>
          <p>
            {ticket.language} · {ticket.format} · {ticket.certificate}
          </p>
        </div>
      </div>
      <div className={styles.info}>
        <h3>
          {ticket.name}, {ticket.city}
        </h3>
        {ticket.address && <p>{ticket.address}</p>}
        <MapLink venue={ticket} />
        <dl className={styles.details}>
          <div>
            <dt>Date</dt>
            <dd>
              {date(ticket.starts, {
                weekday: "short",
                day: "numeric",
                month: "short",
              })}
            </dd>
          </div>
          <div>
            <dt>Time</dt>
            <dd>{time(ticket.starts)} IST</dd>
          </div>
          <div>
            <dt>Screen</dt>
            <dd>{ticket.screen}</dd>
          </div>
          <div>
            <dt>{seats.length === 1 ? "Seat" : "Seats"}</dt>
            <dd className={styles.seats}>
              {seats.map((label) => {
                const kind = ticket.layout && kindAt(ticket.layout, label);
                return (
                  <span key={label}>
                    {label}
                    {(kind === "W" || kind === "C") && " · " + seatKinds[kind]}
                  </span>
                );
              })}
            </dd>
          </div>
        </dl>
      </div>
      {ticket.confirmed && <EntryCode ticket={ticket} />}
    </section>
  );
}
