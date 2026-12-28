"use client";
import { useEffect, useState } from "react";
import { Moon, Sun } from "lucide-react";

export function Theme() {
  const [dark, set] = useState(true);
  useEffect(() => {
    set(document.documentElement.dataset.theme === "dark");
  }, []);
  return (
    <button
      className="mode"
      title={"Switch to " + (dark ? "light" : "dark") + " mode"}
      aria-label={"Switch to " + (dark ? "light" : "dark") + " mode"}
      onClick={() => {
        const next = dark ? "light" : "dark";
        document.documentElement.dataset.theme = next;
        set(!dark);
        try {
          localStorage.setItem("cine-theme", next);
        } catch {}
      }}
    >
      {dark ? <Sun size={18} /> : <Moon size={18} />}
    </button>
  );
}
