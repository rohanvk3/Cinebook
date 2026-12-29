"use client";
import { authApi } from "@/services/auth";
import { startGoogle } from "@/services/managedLogin";
import { useApp } from "@/providers/AppContext";
import Link from "next/link";
import { Action } from "@/components/ui/Progress";
import { Building2, Ticket } from "lucide-react";

export default function StaffLogin({ admin = false }) {
  const { me, signout, run, open, identify, catalog } = useApp();
  const managedUrl = catalog.identity?.url;
  const label = admin ? "Administrator" : "Theatre owner";
  function login(e) {
    e.preventDefault();
    const credentials = Object.fromEntries(new FormData(e.currentTarget));
    run("staffLogin", async () => {
      const { token } = await authApi.staffLogin(admin, credentials);
      sessionStorage.setItem("jwt", token);
      await identify();
    });
  }
  return (
    <section className="ownerPortal">
      <div className="operatorPhoto">
        <Ticket size={38} />
        <h1>{admin ? "Platform management" : "Cinema operations"}</h1>
        <p>
          {admin
            ? "Manage films, cinemas and theatre access across CineBook."
            : "Manage screenings, prepare the snack counter and check tickets at the door."}
        </p>
      </div>
      <div className="operatorForm">
        <Building2 className="red" size={30} />
        <h2>{label} sign in</h2>
        {me ? (
          <>
            <p className="break-words">
              <strong>{me.email}</strong> doesn’t have {label.toLowerCase()}{" "}
              access.
              {!admin &&
                me.role === "CUSTOMER" &&
                " Ask an administrator to assign this email to your cinema, then sign in again."}
            </p>
            <Action
              task="signout"
              className="btn"
              progress="Signing out…"
              onClick={() => signout(false, true)}
            >
              Switch account
            </Action>
          </>
        ) : (
          <>
            <p>
              {admin
                ? "Use the account granted administrator access."
                : "Use the email your administrator assigned to this cinema."}
            </p>
            {managedUrl && (
              <Action
                task="google"
                progress="Opening Google…"
                className="primary w-full"
                onClick={() => run("google", () => startGoogle(managedUrl))}
              >
                Continue with Google
              </Action>
            )}
            {(managedUrl || catalog.google || catalog.otp) && (
              <button
                className={managedUrl ? "btn w-full" : "primary w-full"}
                onClick={() => open(managedUrl ? "staffCode" : "login")}
              >
                {managedUrl ? "Use an email code" : "Sign in with work email"}
              </button>
            )}
            {!managedUrl && (
              <details>
                <summary>Use staff credentials</summary>
                <form onSubmit={login}>
                  <label>
                    Work email
                    <input
                      name="email"
                      type="email"
                      autoComplete="username"
                      required
                    />
                  </label>
                  <label>
                    Password
                    <input
                      type="password"
                      name="password"
                      autoComplete="current-password"
                      required
                    />
                  </label>
                  <Action
                    task="staffLogin"
                    progress="Signing in…"
                    className="primary w-full"
                  >
                    {admin ? "Open admin dashboard" : "Open cinema desk"}
                  </Action>
                </form>
              </details>
            )}
          </>
        )}
        <Link className="link" href={admin ? "/owner" : "/admin"}>
          {me?.role === "ADMIN"
            ? "Back to admin dashboard"
            : me?.role === "OWNER"
              ? "Back to cinema desk"
              : admin
                ? "Theatre owner sign in"
                : "Administrator sign in"}
        </Link>
      </div>
    </section>
  );
}
