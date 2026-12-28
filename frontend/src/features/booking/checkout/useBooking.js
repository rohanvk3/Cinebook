"use client";
import { useEffect, useState } from "react";
import { useApp } from "@/providers/AppContext";
import { useLoad } from "@/hooks/useLoad";
import { bookingApi } from "@/services/booking";

function useHoldCountdown(ticket) {
  const [seconds, setSeconds] = useState(null);
  useEffect(() => {
    if (!ticket || ticket.confirmed) return;
    const end =
      Date.now() + Date.parse(ticket.expires) - Date.parse(ticket.server_time);
    function update() {
      setSeconds(Math.max(0, Math.ceil((end - Date.now()) / 1000)));
    }
    update();
    const timer = setInterval(update, 500);
    return () => clearInterval(timer);
  }, [ticket]);

  return seconds;
}

export function useBooking(id) {
  const request = useLoad(bookingApi.ticketPath(id));
  const { busy } = useApp();
  const [data, setTicket] = useState(null);
  const ticket = data || request.data;
  const seconds = useHoldCountdown(ticket);
  useEffect(() => {
    if (
      !ticket ||
      !(
        (ticket.delivery === "Queued" && ticket.mail && !ticket.cancelled) ||
        ["RETRY", "PENDING", "QUEUED"].includes(ticket.refund_state) ||
        (!ticket.confirmed && ticket.gateway)
      )
    )
      return;
    let live = true;
    const timer = setInterval(
      async () => {
        if (document.hidden || busy) return;
        try {
          const fresh = await bookingApi.ticket(id);
          if (
            live &&
            (fresh.delivery !== ticket.delivery ||
              fresh.refund_state !== ticket.refund_state ||
              fresh.confirmed !== ticket.confirmed ||
              fresh.payment_failed !== ticket.payment_failed)
          )
            setTicket(fresh);
        } catch {}
      },
      ticket.delivery === "Queued" ? 2000 : 5000,
    );
    return () => {
      live = false;
      clearInterval(timer);
    };
  }, [id, ticket, busy]);

  return { request, ticket, setTicket, seconds };
}
