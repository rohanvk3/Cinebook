"use client";
import { useApp } from "@/providers/AppContext";
import { Ticket } from "lucide-react";
import { State } from "@/components/ui/State";

export function Guard({ children, admin = false }) {
  const { me, login } = useApp();
  if (!me)
    return (
      <div className="empty">
        <Ticket size={36} />
        <h2>Sign in to continue</h2>
        <button className="primary" onClick={login}>
          Sign in
        </button>
      </div>
    );
  if (admin && me.role !== "ADMIN")
    return <State error="Only administrators can access this page." />;
  return children;
}
