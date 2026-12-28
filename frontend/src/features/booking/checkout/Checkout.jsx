"use client";
import { detailLink } from "@/lib/links";
import { useDetailId } from "@/hooks/useDetailId";
import { useState } from "react";
import { Timer } from "lucide-react";
import { Back } from "@/components/ui/Back";
import { Guard } from "@/components/common/Guard";
import { State } from "@/components/ui/State";
import { useApp } from "@/providers/AppContext";
import { bookingApi } from "@/services/booking";
import { rupees } from "@/utils/format";
import { Menu } from "./Concessions";
import Link from "next/link";
import { DEFAULT_OFFER } from "@/constants/booking";
import { useBooking } from "./useBooking";
import { usePayment } from "./usePayment";
import TicketCard from "./TicketCard";
import PriceBreakdown from "./PriceBreakdown";
import PaymentActions from "./PaymentActions";
import TicketActions from "./TicketActions";

export default function Ticket() {
  const id = useDetailId();
  return (
    <Guard>
      <Checkout key={id} id={id} />
    </Guard>
  );
}

function Checkout({ id }) {
  const { request, ticket, setTicket, seconds } = useBooking(id);
  const { run, busy } = useApp();
  const [code, setCode] = useState(DEFAULT_OFFER);
  const payment = usePayment(id, ticket, seconds, setTicket);
  if (!ticket)
    return (
      <>
        <Back href="/tickets">My bookings</Back>
        <State {...request} label="Loading your booking…" />
      </>
    );
  const held = !ticket.confirmed,
    expired = held && seconds === 0;

  const editable = held && !expired && !payment.proof;
  function update(items, offer) {
    run("Updating total…", async () => {
      setTicket(await bookingApi.update(id, items, offer));
      setCode(DEFAULT_OFFER);
    });
  }
  return (
    <>
      <Back href="/tickets">My bookings</Back>
      <div className="between">
        <h1>
          {expired
            ? "Hold expired"
            : held
              ? "Review booking"
              : ticket.cancelled
                ? "Booking cancelled"
                : ticket.admitted
                  ? "Checked in"
                  : "Booking confirmed"}
        </h1>
        {held && !expired && seconds != null && (
          <span className="row timer">
            <Timer size={17} />
            {Math.floor(seconds / 60)}:{String(seconds % 60).padStart(2, "0")}
          </span>
        )}
      </div>
      {held && !expired && (
        <a className="jumpTotal" href="#checkoutTotal">
          Review total · {rupees(ticket.total)} ↓
        </a>
      )}
      <div className="split mt-6">
        <div className="stack">
          <TicketCard ticket={ticket} />
          {editable && <Menu ticket={ticket} busy={busy} save={update} />}
        </div>
        <aside id="checkoutTotal" className="panel summary">
          <PriceBreakdown
            ticket={ticket}
            editable={editable}
            code={code}
            setCode={setCode}
            update={update}
          />
          {expired ? (
            <Link
              className="primary"
              href={detailLink("seats", ticket.showing)}
            >
              Select seats again
            </Link>
          ) : held ? (
            <PaymentActions
              ticket={ticket}
              payment={payment}
              seconds={seconds}
              setTicket={setTicket}
            />
          ) : (
            !ticket.cancelled && (
              <TicketActions ticket={ticket} setTicket={setTicket} />
            )
          )}
        </aside>
      </div>
    </>
  );
}
