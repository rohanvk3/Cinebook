"use client";
import { useApp, Context } from "@/providers/AppContext";
import StaffLogin from "./StaffLogin";
import { Desk } from "./AdminDashboard";

export default function OwnerDesk() {
  const ctx = useApp();
  const { me, venues } = ctx;
  if (me?.role === "OWNER") {
    const assigned = venues.filter((t) => t.id === me.owner_theatre);
    if (!assigned.length)
      return (
        <p>This cinema is unavailable. Contact the platform administrator.</p>
      );
    return (
      <Context.Provider value={{ ...ctx, venues: assigned }}>
        <Desk owner={assigned[0]} />
      </Context.Provider>
    );
  }
  return <StaffLogin />;
}
