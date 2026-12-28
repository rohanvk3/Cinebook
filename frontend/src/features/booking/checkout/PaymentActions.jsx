"use client";
import { detailLink } from "@/lib/links";
import { useRouter } from "next/navigation";
import { useApp } from "@/providers/AppContext";
import { bookingApi } from "@/services/booking";
import { paymentsApi } from "@/services/payments";
import { Action } from "@/components/ui/Progress";

export default function PaymentActions({
  ticket,
  payment,
  seconds,
  setTicket,
}) {
  const { run, busy } = useApp();
  const router = useRouter();
  const { error, phase, proof, pay } = payment;
  function release() {
    run("release", async () => {
      await bookingApi.release(ticket.id);
      router.replace(detailLink("seats", ticket.showing));
    });
  }

  return (
    <>
      {(error || ticket.payment_failed) && (
        <div className="offer" role="alert">
          <b>{error || "Payment failed"}</b>
          <p>
            Your seats stay on hold until the timer expires. Check My bookings
            if payment went through.
          </p>
        </div>
      )}
      <Action
        type="button"
        className="primary w-full"
        task="pay"
        progress={phase}
        disabled={seconds === null}
        onClick={pay}
      >
        {proof
          ? "Check payment status"
          : error || ticket.payment_failed
            ? "Retry payment"
            : ticket.gateway
              ? "Pay securely"
              : "Confirm booking"}
      </Action>
      {!ticket.gateway && !ticket.payment_failed && (
        <button
          className="link mt-3"
          disabled={busy}
          onClick={() =>
            run("Simulating failure…", async () =>
              setTicket(await paymentsApi.simulateFailure(ticket.id)),
            )
          }
        >
          Simulate payment failure
        </button>
      )}
      {!proof && (
        <Action
          task="release"
          progress="Releasing seats…"
          className="btn w-full my-3"
          onClick={release}
        >
          Release & change seats
        </Action>
      )}
      <p>
        {ticket.gateway
          ? "Test mode · No real money will be charged."
          : "Demo checkout. No payment will be taken."}{" "}
        You can cancel up to two hours before showtime.
      </p>
    </>
  );
}
