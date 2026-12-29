"use client";
import { useEffect, useState } from "react";
import { Mail } from "lucide-react";
import { Action } from "@/components/ui/Progress";
import { provider, startGoogle, exchange } from "@/services/managedLogin";

export default function ManagedLogin({
  url,
  run,
  identify,
  open,
  busy,
  staffCode,
}) {
  const [email, setEmail] = useState("");
  const [sent, setSent] = useState(false);
  const [wait, setWait] = useState(0);
  const [problem, setProblem] = useState("");
  useEffect(() => {
    if (!wait) return;
    const id = setTimeout(() => setWait(wait - 1), 1000);
    return () => clearTimeout(id);
  }, [wait]);

  function send() {
    if (wait || busy) return;
    run("sendCode", async () => {
      setProblem("");
      const auth = await provider(url);
      const { error } = await auth.emailOtp
        .sendVerificationOtp({
          email: email.trim().toLowerCase(),
          type: "sign-in",
        })
        .catch(() => ({ error: true }));
      if (error)
        return setProblem(
          "We couldn't send a code. Check your address or try Google.",
        );
      setSent(true);
      setWait(60);
    });
  }
  function submit(e) {
    e.preventDefault();
    if (!sent) return send();
    const otp = new FormData(e.currentTarget).get("code");
    run("checkCode", async () => {
      setProblem("");
      const auth = await provider(url);
      const { error } = await auth.signIn
        .emailOtp({ email: email.trim().toLowerCase(), otp })
        .catch(() => ({ error: true }));
      if (error)
        return setProblem(
          "That code didn't work. Check it or request a new code.",
        );
      await exchange(auth);
      await identify();
      open("");
    });
  }

  return (
    <>
      <div className="loginMark">
        <Mail size={22} />
      </div>
      <h2>
        {sent
          ? "Check your inbox"
          : staffCode
            ? "Staff email sign in"
            : "Sign in to CineBook"}
      </h2>
      {!sent && !staffCode && (
        <>
          <p className="sub mt-2 mb-5">
            New here? Your first sign-in creates your account.
          </p>
          <Action
            className="btn w-full"
            task="google"
            progress="Opening Google…"
            onClick={() => run("google", () => startGoogle(url))}
          >
            <svg width="19" height="19" viewBox="0 0 24 24" aria-hidden="true">
              <path
                fill="#4285f4"
                d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92a5.06 5.06 0 0 1-2.2 3.32v2.77h3.57c2.08-1.92 3.27-4.75 3.27-8.1Z"
              />
              <path
                fill="#34a853"
                d="M12 23c2.97 0 5.46-.98 7.28-2.65l-3.57-2.77A6.6 6.6 0 0 1 12 18.64a6.58 6.58 0 0 1-6.16-4.54H2.15v2.84A11 11 0 0 0 12 23Z"
              />
              <path
                fill="#fbbc05"
                d="M5.84 14.1a6.74 6.74 0 0 1 0-4.2V7.06H2.15a11.01 11.01 0 0 0 0 9.88z"
              />
              <path
                fill="#ea4335"
                d="M12 5.36c1.62 0 3.06.56 4.2 1.64l3.14-3.15A10.53 10.53 0 0 0 12 1a11 11 0 0 0-9.85 6.06L5.84 9.9A6.58 6.58 0 0 1 12 5.36Z"
              />
            </svg>
            Continue with Google
          </Action>
          <p className="sub text-center my-4">or use an email code</p>
        </>
      )}
      <form onSubmit={submit}>
        {!sent ? (
          <label>
            Email address
            <input
              type="email"
              required
              autoComplete="email"
              placeholder="you@example.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          </label>
        ) : (
          <>
            <p className="sub break-words my-3">
              Enter the code sent to <b>{email}</b>. Check spam if you don't see
              it.
            </p>
            <label>
              Verification code
              <input
                type="text"
                inputMode="numeric"
                autoComplete="one-time-code"
                name="code"
                pattern="[0-9]{6}"
                placeholder="6-digit code"
                maxLength={6}
                required
              />
            </label>
          </>
        )}
        {problem && (
          <p role="alert" className="text-red-500 my-2">
            {problem}
          </p>
        )}
        <Action
          className="primary w-full"
          task={sent ? "checkCode" : "sendCode"}
          progress={sent ? "Verifying…" : "Sending…"}
          disabled={!sent && wait > 0}
        >
          <Mail size={17} />
          {sent
            ? "Verify and sign in"
            : wait
              ? "Try again in " + wait + "s"
              : "Send email code"}
        </Action>
      </form>
      {sent ? (
        <div className="between mt-4">
          <button
            disabled={busy}
            className="link"
            onClick={() => {
              setSent(false);
              setProblem("");
            }}
          >
            Change email
          </button>
          <Action
            task="sendCode"
            progress="Sending…"
            className="link"
            disabled={wait > 0}
            onClick={send}
          >
            {wait ? "Resend in " + wait + "s" : "Resend code"}
          </Action>
        </div>
      ) : null}
    </>
  );
}
