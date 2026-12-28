"use client";
import { useEffect, useRef, useState } from "react";
import { useApp } from "@/providers/AppContext";
import { bookingApi } from "@/services/booking";
import { checkout } from "@/features/payments/razorpay";

export function usePayment(id, ticket, seconds, setTicket) {
  const { run, me } = useApp();
  const [error, setError] = useState("");
  const [phase, setPhase] = useState("Confirming booking…");
  const [proof, setProof] = useState(null);
  const payment = useRef(null);
  useEffect(() => () => payment.current?.abort(), [id]);
  useEffect(() => {
    if (seconds === 0) payment.current?.abort();
  }, [seconds]);
  function pay() {
    run("pay", async () => {
      setError("");
      let submitted = proof;
      try {
        if (ticket.gateway && !submitted) {
          const controller = new AbortController();
          payment.current = controller;
          try {
            submitted = await checkout(
              id,
              me,
              seconds,
              setPhase,
              controller.signal,
            );
          } finally {
            payment.current = null;
          }
          setProof(submitted);
        }
        setPhase(ticket.gateway ? "Verifying payment…" : "Confirming booking…");

        const confirmed = await bookingApi.confirm(id, submitted);
        setProof(null);
        setTicket(confirmed);
      } catch (e) {
        if (submitted) {
          setError(
            "Waiting for Razorpay verification. Check status without paying again.",
          );
        } else if (e.name !== "AbortError") {
          setError(e.message);
          document
            .getElementById("checkoutTotal")
            ?.scrollIntoView({ block: "start" });
        }
      }
    });
  }

  return { proof, error, phase, pay };
}
