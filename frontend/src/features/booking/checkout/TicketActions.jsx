"use client";
import { useState } from "react";
import { calendar } from "@/utils/reminder";
import { pdfFile, receiptFile } from "./ticketFiles";
import styles from "./Ticket.module.css";
import { Printer, FileDown, CalendarPlus, ReceiptText } from "lucide-react";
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
    <div className={styles.controls}>
      <Action
        task="pdf"
        className="primary w-full"
        progress="Preparing PDF…"
        onClick={() => run("pdf", () => pdfFile(ticket.id))}
      >
        <FileDown size={17} />
        Download PDF ticket
      </Action>
      <div className={styles.tools}>
        <Action
          className="btn"
          task="receipt"
          progress="Preparing receipt…"
          onClick={() => run("receipt", () => receiptFile(ticket.id))}
        >
          <ReceiptText size={18} /> GST receipt
        </Action>
        {Date.parse(ticket.starts) > Date.now() && (
          <button
            className="btn"
            onClick={() => {
              calendar(ticket);
              notify(
                "Import the .ics file into your calendar for a one-hour reminder.",
              );
            }}
          >
            <CalendarPlus size={18} /> Add to calendar
          </button>
        )}
        <button className="btn" onClick={() => window.print()}>
          <Printer size={17} />
          Print ticket
        </button>
      </div>
      {ticket.mail && <TicketEmail ticket={ticket} setTicket={setTicket} />}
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
            className={styles.cancel}
            onClick={() => setShowCancelPrompt(true)}
          >
            Cancel booking
          </button>
        ))}
    </div>
  );
}
