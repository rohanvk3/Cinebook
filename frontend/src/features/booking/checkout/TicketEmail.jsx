"use client";
import { bookingApi } from "@/services/booking";
import { useState, useEffect } from "react";
import { MailCheck, MailWarning } from "lucide-react";
import { Action, Spinner } from "@/components/ui/Progress";
import { useApp } from "@/providers/AppContext";

export default function TicketEmail({ ticket, setTicket }) {
  const { run } = useApp();
  const [wait, count] = useState(0);
  const queued = ticket.delivery === "Queued",
    sent = ticket.delivery === "Submitted to SMTP",
    failed = ticket.delivery === "Delivery failed";
  useEffect(() => {
    if (!ticket.mail_attempt_at) return;
    const until =
      Date.now() +
      60000 +
      Date.parse(ticket.mail_attempt_at) -
      Date.parse(ticket.server_time);
    function check() {
      count(Math.max(0, Math.ceil((until - Date.now()) / 1000)));
    }
    check();
    const timer = setInterval(check, 1000);
    return () => clearInterval(timer);
  }, [ticket.mail_attempt_at, ticket.server_time]);
  return (
    <section className="ticketMail" aria-live="polite">
      <div className={"row mailState" + (failed ? " failed" : "")}>
        {queued ? (
          <Spinner label="Sending ticket…" />
        ) : sent ? (
          <>
            <MailCheck size={18} />
            Email accepted for delivery
          </>
        ) : failed ? (
          <>
            <MailWarning size={18} />
            Email delivery failed
          </>
        ) : (
          "Ticket email"
        )}
      </div>
      <p className="break-all">{ticket.email_target}</p>
      {failed && (
        <p>
          Your booking is confirmed. Download your ticket PDF or try sending the
          email again later.
        </p>
      )}
      {!queued && ticket.mail_attempts < 4 && (
        <Action
          task="sendTicket"
          progress="Queueing email…"
          className="link mt-3"
          disabled={wait > 0}
          onClick={() =>
            run("sendTicket", async () =>
              setTicket(await bookingApi.email(ticket.id)),
            )
          }
        >
          {wait
            ? "Resend in " + wait + "s"
            : ticket.mail_attempts
              ? "Resend ticket"
              : "Email ticket"}
        </Action>
      )}
    </section>
  );
}
