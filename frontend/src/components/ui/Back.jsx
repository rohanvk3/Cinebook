"use client";
import Link from "next/link";
import { ArrowLeft } from "lucide-react";

export function Back({ href = "/", children = "Home" }) {
  return (
    <Link className="back row" href={href}>
      <ArrowLeft size={16} />
      {children}
    </Link>
  );
}
