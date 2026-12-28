"use client";
import { QRCodeCanvas } from "qrcode.react";
import MapLink from "@/features/cinemas/MapLink";
import { CheckCircle2, Copy } from "lucide-react";
import { Poster } from "@/components/common/Poster";
import { useApp } from "@/providers/AppContext";
import { find, when, status } from "@/utils/format";
import { kindAt, seatKinds } from "@/utils/seatPlan.mjs";

export default function TicketCard({ ticket }) {
  const { movies, run, notify } = useApp();
  const { id } = ticket;
  const held = !ticket.confirmed;
  return (
    <section className="panel paper">
      <div className="row">
        <Poster small movie={find(movies, ticket.movie) || ticket} />
        <div>
          <h2>{ticket.title}</h2>
          <p>
            {ticket.language} · {ticket.format} · {ticket.certificate}
          </p>
        </div>
      </div>
      <hr />
      <h3>{when(ticket.starts)} IST</h3>
      <p>
        {ticket.name}, {ticket.city}
      </p>
      <p>{ticket.address}</p>
      <MapLink venue={ticket} />
      <div className="row gap-8 mt-5">
        <div>
          <small>SCREEN</small>
          <h3>{ticket.screen}</h3>
        </div>
        <div>
          <small>SEATS</small>
          <h3>{ticket.seats}</h3>
          {ticket.layout &&
            ticket.seats.split(/,\s*/).map((label) => {
              const kind = kindAt(ticket.layout, label);
              return (
                (kind === "W" || kind === "C") && (
                  <p key={label}>
                    {label} · {seatKinds[kind]}
                  </p>
                )
              );
            })}
        </div>
      </div>
      {!held && (
        <div className="stub row">
          {!ticket.cancelled && (
            <div>
              <QRCodeCanvas
                size={410}
                style={{ width: 118, height: "auto", maxWidth: "100%" }}
                value={ticket.id}
                level="M"
                marginSize={4}
              />
              <button
                className="link"
                onClick={(e) => {
                  const qr = e.currentTarget.previousElementSibling;
                  const a = document.createElement("a");
                  a.href = qr.toDataURL("image/png");
                  a.download = "CineBook-QR-" + ticket.id + ".png";
                  a.click();
                }}
              >
                Save QR
              </button>
            </div>
          )}
          <div>
            <b className="row">
              <CheckCircle2 size={17} />
              {status(ticket)}
            </b>
            <p className="break-all my-2 text-xs">{id}</p>
            <button
              className="link"
              onClick={() =>
                run("Copying booking ID…", async () => {
                  await navigator.clipboard.writeText(id);
                  notify("Booking ID copied");
                })
              }
            >
              <Copy size={14} />
              Copy booking ID
            </button>
          </div>
        </div>
      )}
    </section>
  );
}
