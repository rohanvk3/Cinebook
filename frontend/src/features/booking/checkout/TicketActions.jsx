"use client";
import { useState } from "react";
import { calendar } from "@/utils/reminder";
import { pdfFile, receiptFile } from "./ticketFiles";
import { Printer, FileDown } from "lucide-react";
import { useApp } from "@/providers/AppContext";
import { bookingApi } from "@/services/booking";
import TicketEmail from "./TicketEmail";
import { Action } from "@/components/ui/Progress";

export default function TicketActions({ ticket, setTicket }) {
  const { run, busy, notify } = useApp();
  const [showCancelPrompt, setShowCancelPrompt] = useState(false);
  function cancel() {
    run("cancel", async () => {
      setTicket(await bookingApi.cancel(ticket.id));
      setShowCancelPrompt(false);
      notify("Booking cancelled. Seats released.");
    });
  }

  return (
    <>
      <Action
        task="pdf"
        className="primary w-full"
        progress="Preparing PDF…"
        onClick={() => run("pdf", () => pdfFile(ticket.id))}
      >
        <FileDown size={17} />
        Download PDF ticket
      </Action>
      <Action
        className="btn w-full mt-3"
        task="receipt"
        progress="Preparing receipt…"
        onClick={() => run("receipt", () => receiptFile(ticket.id))}
      >
        Download GST receipt
      </Action>
      {Date.parse(ticket.starts) > Date.now() && (
        <button
          className="btn w-full mt-3"
          onClick={() => {
            calendar(ticket);
            notify(
              "Import the .ics file into your calendar for a one-hour reminder.",
            );
          }}
        >
          Add to calendar
        </button>
      )}
      <button className="btn w-full mt-3" onClick={() => window.print()}>
        <Printer size={17} />
        Print ticket
      </button>
      <TicketEmail ticket={ticket} setTicket={setTicket} />
      {ticket.payment_ref && <p>Test payment · {ticket.payment_ref}</p>}
      {ticket.can_cancel &&
        (showCancelPrompt ? (
          <div className="mt-4">
            <b>Release all seats?</b>
            <div className="between mt-3">
              <button onClick={() => setShowCancelPrompt(false)}>
                Keep ticket
              </button>
              <Action
                task="cancel"
                progress="Cancelling…"
                className="link"
                disabled={busy}
                onClick={cancel}
              >
                Yes, cancel
              </Action>
            </div>
          </div>
        ) : (
          <button
            className="link mt-5"
            onClick={() => setShowCancelPrompt(true)}
          >
            Cancel booking
          </button>
        ))}
    </>
  );
}
