"use client";
import { PageLoading } from "@/components/ui/Progress";

export function State({ error, reload, label }) {
  if (!error) return <PageLoading label={label} />;
  return (
    <div className="empty" role="alert">
      {error}
      {reload && <button onClick={reload}>Try again</button>}
    </div>
  );
}
