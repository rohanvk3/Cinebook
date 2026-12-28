"use client";
import { authApi } from "@/services/auth";
import { useState, useEffect } from "react";
import { Action } from "@/components/ui/Progress";

export default function CodeForm({ registration, open, busy, run, identify }) {
  const [mode, setMode] = useState(""),
    [email, setEmail] = useState(""),
    [seconds, tick] = useState(0);
  const purpose = registration ? "REGISTER" : "LOGIN";
  useEffect(() => {
    if (seconds > 0) {
      const timer = setTimeout(() => tick(seconds - 1), 1000);
      return () => clearTimeout(timer);
    }
  }, [seconds]);
  function send() {
    run(mode ? "resend" : "otp", async () => {
      const result = await authApi.sendCode(email, purpose);
      setMode(result.mode);
      tick(60);
    });
  }
  function submit(e) {
    e.preventDefault();
    if (!mode) return send();
    const form = Object.fromEntries(new FormData(e.currentTarget));
    run("otp", async () => {
      const result = await authApi.verifyCode(registration, {
        ...form,
        email,
        ...(registration ? {} : { purpose }),
      });
      sessionStorage.setItem("jwt", result.token);
      await identify();
      open("");
    });
  }
  return (
    <>
      <h2>
        {registration
          ? mode
            ? "Verify your email"
            : "Create an account"
          : "Sign in by email"}
      </h2>
      <form onSubmit={submit}>
        <label>
          Email address
          <input
            type="email"
            autoComplete="email"
            value={email}
            readOnly={!!mode}
            onChange={(e) => setEmail(e.target.value.trim())}
            required
          />
        </label>
        {mode ? (
          <>
            <small>
              {registration
                ? "Use your verification code within 10 minutes. "
                : "Use your code within 10 minutes. "}
              {mode === "local" ? (
                <>
                  Open the latest message in{" "}
                  <strong>%USERPROFILE%\.cinebook\otp</strong> on the server PC.
                </>
              ) : (
                "Check your inbox."
              )}
            </small>
            <label>
              6-digit code
              <input
                inputMode="numeric"
                autoComplete="one-time-code"
                name="code"
                required
                maxLength={6}
                pattern="[0-9]{6}"
              />
            </label>
            {registration && (
              <label>
                Full name
                <input
                  name="name"
                  autoComplete="name"
                  required
                  maxLength={60}
                />
              </label>
            )}
          </>
        ) : (
          <small>
            {registration
              ? "Enter the code we send and add your name."
              : "Use the email you registered with CineBook."}
          </small>
        )}
        <Action
          task="otp"
          progress={!mode ? "Sending code…" : "Verifying…"}
          className="primary"
        >
          {!mode
            ? "Send code"
            : registration
              ? "Verify and create account"
              : "Verify and sign in"}
        </Action>
        {mode && (
          <Action
            task="resend"
            progress="Sending…"
            type="button"
            disabled={busy || seconds > 0}
            className="link"
            onClick={send}
          >
            {seconds ? "Resend in " + seconds + "s" : "Resend code"}
          </Action>
        )}
      </form>
      {mode && (
        <button
          className="link mt-4"
          disabled={busy}
          onClick={() => {
            setMode("");
            tick(0);
          }}
        >
          Change email address
        </button>
      )}
      <button
        className="link mt-4"
        disabled={busy}
        onClick={() => open("login")}
      >
        Back to sign in
      </button>
    </>
  );
}
