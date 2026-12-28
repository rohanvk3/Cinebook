"use client";
import { Star } from "lucide-react";

export function Score({ movie: m }) {
  return (
    <span className="row score">
      <Star size={15} fill="currentColor" />
      {Number(m.rating) ? Number(m.rating).toFixed(1) : "New"}
      {Number(m.rating) > 0 && (
        <span className="font-medium opacity-75">/10</span>
      )}
    </span>
  );
}
