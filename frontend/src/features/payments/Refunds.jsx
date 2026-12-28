"use client";
import { paymentsApi } from "@/services/payments";
import { useLoad } from "@/hooks/useLoad";
import { useApp } from "@/providers/AppContext";
import { State } from "@/components/ui/State";
import { rupees, when } from "@/utils/format";
import { refundText } from "@/constants/payments";

export default function Refunds({ admin = false }) {
  const req = useLoad(paymentsApi.refundsPath(admin)),
    payments = useLoad(admin ? paymentsApi.paymentsPath : null);
  const { busy, run, notify } = useApp();
  return (
    <>
      <div className="between mb-5">
        <h2>Refunds</h2>
        <button
          className="btn"
          onClick={() => {
            req.reload();
            payments.reload();
          }}
        >
          Refresh
        </button>
      </div>
      {!req.data ? (
        <State {...req} />
      ) : !req.data.length ? (
        <p>No refunds yet.</p>
      ) : (
        req.data.map((r) => (
          <article key={r.id} className="panel mb-3 break-words">
            <div className="between">
              <b>{refundText[r.state]}</b>
              <b>{rupees(r.paise / 100)}</b>
            </div>
            <p>
              {r.reason} · {when(r.created)}
            </p>
            <small>Booking {r.booking}</small>
            {r.provider_id && <p>Test reference {r.provider_id}</p>}
            {admin && r.state === "REVIEW" && (
              <button
                disabled={busy}
                className="btn mt-3"
                onClick={() =>
                  run(async () => {
                    await paymentsApi.retryRefund(r.id);
                    req.reload();
                    notify("Status check scheduled");
                  })
                }
              >
                Check again
              </button>
            )}
          </article>
        ))
      )}
      {admin && (
        <>
          <h2 className="mt-6">Test payment orders</h2>
          {!payments.data ? (
            <State {...payments} />
          ) : !payments.data.length ? (
            <p>No Razorpay test orders yet.</p>
          ) : (
            payments.data.map((o) => (
              <article className="panel mt-3 break-words" key={o.order_id}>
                <div className="between">
                  <b>{o.state}</b>
                  <b>{rupees(o.paise / 100)}</b>
                </div>
                <p>
                  {o.order_id} · {when(o.created)}
                </p>
                <small>Booking {o.booking}</small>
              </article>
            ))
          )}
        </>
      )}
    </>
  );
}
