"use client";
import { TOAST_MS } from "@/constants/app";
import { useState, useRef, useEffect } from "react";

export function useOperation() {
  const [operation, setOperation] = useState("");
  const [toast, notify] = useState("");
  const working = useRef(false);
  useEffect(() => {
    if (!toast) return;
    const id = setTimeout(() => notify(""), TOAST_MS);
    return () => clearTimeout(id);
  }, [toast]);
  async function run(task, fn) {
    if (typeof task === "function") {
      fn = task;
      task = "Saving changes…";
    }
    if (working.current) return;
    working.current = true;
    setOperation(task);
    notify("");
    try {
      await fn();
    } catch (e) {
      notify(
        e.message === "Failed to fetch"
          ? "Connection lost. Please try again."
          : e.message,
      );
    } finally {
      working.current = false;
      setOperation("");
    }
  }
  return { run, operation, busy: !!operation, toast, notify };
}
