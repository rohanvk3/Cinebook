"use client";
import { adminApi } from "@/services/admin";
import { useState } from "react";
import { CreditCard, Mail, Film, CheckCircle2 } from "lucide-react";
import { Action } from "@/components/ui/Progress";
import { State } from "@/components/ui/State";
import { useLoad } from "@/hooks/useLoad";
import { useApp } from "@/providers/AppContext";

export default function Integrations() {
  const webhook = useLoad(adminApi.webhookPath);
  const req = useLoad(adminApi.integrationsPath);
  const [result, set] = useState(null);
  const { run } = useApp();
  if (!req.data) return <State {...req} label="Loading integrations…" />;
  const { gateway, tickets, mail, codes } = req.data;
  return (
    <>
      <div className="between flex-wrap gap-3 mb-5">
        <h2>Connections</h2>
        <Action
          task="connections"
          progress="Checking…"
          className="primary"
          onClick={() =>
            run("connections", async () => {
              set(null);
              set(await adminApi.checkIntegrations());
            })
          }
        >
          Check connections
        </Action>
      </div>
      <div className="grid gap-4 md:grid-cols-2">
        {[
          [
            CreditCard,
            "Razorpay",
            gateway ? "Test checkout enabled" : "Demo checkout",
            result?.payment,
            gateway
              ? "Payment is verified before we issue a ticket. No real charges."
              : "Add a Razorpay test Key ID and Key Secret to open hosted checkout.",
          ],
          [
            Mail,
            "Ticket email",
            tickets,
            result?.smtp,
            (mail
              ? "Confirmed bookings include a QR attachment. "
              : "Delivery is off. On Render, set BREVO_SMTP_LOGIN, BREVO_SMTP_KEY and CINEBOOK_MAIL_FROM. ") +
              (codes === "smtp"
                ? "Sign-in codes use SMTP."
                : codes === "local"
                  ? "Sign-in codes go to the local inbox."
                  : codes === "managed"
                    ? "Google and email codes use Neon Auth."
                    : "Email codes are off."),
          ],
          [
            Film,
            "TMDB",
            "Movie search and trailers",
            result?.tmdb,
            "Check the read token here, then use the movie catalogue to import a film.",
          ],
        ].map(([Icon, name, mode, status, detail]) => (
          <section key={name} className="panel">
            <h3 className="row">
              <Icon color="#e62e4c" size={22} />
              {name}
            </h3>
            <div className="my-3 font-bold">{mode}</div>
            <p>{detail}</p>
            {status && (
              <p
                role="status"
                className="row mt-4 font-bold"
                style={{
                  color: status === "Connected" ? "#12724e" : "#90490b",
                }}
              >
                {status === "Connected" && <CheckCircle2 size={17} />}
                {status}
              </p>
            )}
          </section>
        ))}
      </div>
      <section className="panel mt-5">
        <h3>Razorpay test webhook</h3>
        {webhook.data ? (
          <p className="my-2">
            {webhook.data.enabled
              ? "Listening for signed events"
              : "Off · Payment status uses polling when test checkout is enabled"}{" "}
            · {webhook.data.received} unique events received
          </p>
        ) : (
          <State {...webhook} />
        )}
        <code className="break-all">/api/public/razorpay/webhook</code>
      </section>
      <section className="panel mt-5">
        <h3>Windows setup</h3>
        <p className="my-2">
          Run <b>deploy/windows/Configure-CineBook.cmd</b>, restart CineBook and
          check both connections here.
        </p>
        <small>
          These checks read a test order list and connect to your mail server.
          They never charge a card or send email.
        </small>
      </section>
    </>
  );
}
