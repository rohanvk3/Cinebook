"use client";
import { useApp } from "@/providers/AppContext";
import { Film } from "lucide-react";

export function Spinner({ label }) {
  return (
    <span role="status" className="pending" aria-live="polite">
      <span aria-hidden="true" className="loadingRing" />
      {label}
    </span>
  );
}

export function PageLoading({ label = "Loading…" }) {
  return (
    <div className="pageLoading" role="status" aria-live="polite">
      <span className="reel" aria-hidden="true">
        <span className="loadingRing" />
        <Film size={21} strokeWidth={2.4} />
      </span>
      {label}
    </div>
  );
}

export function Action({ task, progress, disabled, children, ...props }) {
  const { busy, operation } = useApp();
  const active = operation === task;
  return (
    <button {...props} disabled={busy || disabled} aria-busy={active}>
      {active ? <Spinner label={progress} /> : children}
    </button>
  );
}
