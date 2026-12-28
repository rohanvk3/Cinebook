"use client";
import { useParams, useSearchParams } from "next/navigation";
import { exported } from "@/lib/links";

export function useDetailId() {
  const params = useParams();
  const query = useSearchParams();
  const value = exported ? query.get("id") : params.id;
  return typeof value === "string" &&
    /^(?:[0-9]{1,10}|[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12})$/i.test(value)
    ? value
    : "0";
}
