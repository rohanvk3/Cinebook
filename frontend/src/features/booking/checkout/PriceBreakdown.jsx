"use client";
import { Tag } from "lucide-react";
import { useApp } from "@/providers/AppContext";
import { rupees } from "@/utils/format";
import { refundText } from "@/constants/payments";
import { Bill } from "./Concessions";
import { DEFAULT_OFFER, OFFERS } from "@/constants/booking";

export default function PriceBreakdown({
  ticket,
  editable,
  code,
  setCode,
  update,
}) {
  const { busy } = useApp();
  return (
    <>
      <h3>Price breakdown</h3>
      <hr />
      <div className="between sub">
        Tickets ({ticket.seats.split(",").length})
        <b>{rupees(ticket.subtotal)}</b>
      </div>
      <div className="between sub">
        Booking fee<b>{rupees(ticket.fee)}</b>
      </div>
      <Bill ticket={ticket} />{" "}
      {ticket.discount > 0 && (
        <div className="between sub">
          {ticket.offer_code}
          <b>−{rupees(ticket.discount)}</b>
        </div>
      )}
      {editable && (
        <div className="offer">
          {ticket.discount ? (
            <div className="between">
              Offer applied
              <button
                disabled={busy}
                className="link"
                onClick={() => update(ticket.items, "")}
              >
                Remove
              </button>
            </div>
          ) : (
            <>
              <b className="row">
                <Tag size={16} />
                Available offers
              </b>
              <div className="promos">
                {OFFERS.map(([name, desc]) => (
                  <button
                    key={name}
                    disabled={busy}
                    aria-pressed={code === name}
                    onClick={() => setCode(name)}
                  >
                    <b>{name}</b>
                    <span>{desc}</span>
                  </button>
                ))}
              </div>
              <div className="row mt-2">
                <input
                  placeholder="Offer code"
                  value={code}
                  onChange={(e) => setCode(e.target.value)}
                />
                <button
                  disabled={busy}
                  className="link"
                  onClick={() =>
                    update(ticket.items, code.trim() || DEFAULT_OFFER)
                  }
                >
                  Apply
                </button>
              </div>
            </>
          )}
        </div>
      )}
      <hr />
      <div className="between mb-5">
        <h3>Total</h3>
        <h2>{rupees(ticket.total)}</h2>
      </div>
      {ticket.cancelled && ticket.refund_state && (
        <section className="offer">
          <b>
            {refundText[ticket.refund_state]} · {rupees(ticket.total)}
          </b>
          <p>
            {ticket.refund_state === "SIMULATED"
              ? "Demo only. No money moved."
              : ticket.refund_id || "Check My bookings → Refunds for updates."}
          </p>
        </section>
      )}
    </>
  );
}
