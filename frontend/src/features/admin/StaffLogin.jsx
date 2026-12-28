"use client";
import { authApi } from "@/services/auth";
import { useApp } from "@/providers/AppContext";
import Link from "next/link";
import { Action } from "@/components/ui/Progress";
import { Building2, Ticket } from "lucide-react";

export default function StaffLogin({ admin = false }) {
  const { me, signout, run, login: loginByCode } = useApp();
  const label = admin ? "Administrator" : "Theatre owner";
  function login(e) {
    e.preventDefault();
    const credentials = Object.fromEntries(new FormData(e.currentTarget));
    run("staffLogin", async () => {
      const { token } = await authApi.staffLogin(admin, credentials);
      sessionStorage.setItem("jwt", token);
      window.location.reload();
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
            <p>
              You're signed in as {me.name}. Switch to your{" "}
              {label.toLowerCase()}
              account to continue.
            </p>
            <button className="btn" onClick={signout}>
              Sign out
            </button>
          </>
        ) : (
          <>
            <button className="primary w-full" onClick={loginByCode}>
              Sign in with work email
            </button>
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
          </>
        )}
        <Link className="link" href={admin ? "/owner" : "/admin"}>
          {admin ? "Theatre owner sign in" : "Administrator sign in"}
        </Link>
      </div>
    </section>
  );
}
