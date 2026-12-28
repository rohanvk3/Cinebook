"use client";
import { useApp } from "@/providers/AppContext";
import { Bookmark } from "lucide-react";

export function Save({ movie: m }) {
  const { saved, toggle } = useApp(),
    on = saved.includes(m.id);
  return (
    <button
      aria-label={(on ? "Unsave " : "Save ") + m.title}
      aria-pressed={on}
      className={"save " + (on ? "on" : "")}
      onClick={() => toggle(m.id)}
    >
      <Bookmark fill={on ? "currentColor" : "none"} size={18} />
    </button>
  );
}
