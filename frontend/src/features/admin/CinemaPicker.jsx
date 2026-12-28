"use client";
import { useApp } from "@/providers/AppContext";

export default function CinemaPicker({ value, onChange }) {
  const { venues } = useApp();
  return (
    <select
      aria-label="Cinema"
      value={value}
      onChange={(e) => onChange(+e.target.value)}
    >
      {venues.map((t) => (
        <option key={t.id} value={t.id}>
          {t.name} · {t.city}
        </option>
      ))}
    </select>
  );
}
