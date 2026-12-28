"use client";
import Audit from "./Audit";
import Owners from "./Owners";
import Batch from "./Batch";
import Analytics from "./Analytics";
import Integrations from "./Integrations";
import Refunds from "@/features/payments/Refunds";
import Import from "@/features/admin/MovieImport";
import { InventoryEditor } from "./InventoryEditor";
import { ScreenEditor } from "./ScreenEditor";
import { useState } from "react";
import StaffLogin from "./StaffLogin";
import { useApp } from "@/providers/AppContext";
import { Back } from "@/components/ui/Back";

import Overview from "./Overview";
import Gate from "./Gate";
import Manage from "./Manage";
export default function Admin() {
  const { me } = useApp();
  return me?.role === "ADMIN" ? <Desk /> : <StaffLogin admin />;
}
export function Desk({ owner }) {
  const [tab, change] = useState(owner ? "Analytics" : "Overview");
  return (
    <>
      <Back />
      {owner && <p className="red">THEATRE OWNER · {owner.city}</p>}
      <h1>{owner ? owner.name : "Cinema management"}</h1>
      <div className="row filters my-6 flex-wrap">
        {(owner
          ? [
              "Analytics",
              "Shows",
              "Bulk schedule",
              "Layouts",
              "Stock",
              "Check-in",
            ]
          : [
              "Overview",
              "Analytics",
              "Movies",
              "TMDB",
              "Cinemas",
              "Owners",
              "Shows",
              "Bulk schedule",
              "Layouts",
              "Stock",
              "Payments",
              "Integrations",
              "Activity log",
              "Check-in",
            ]
        ).map((k) => (
          <button
            key={k}
            className={tab === k ? "selected" : ""}
            onClick={() => change(k)}
          >
            {k}
          </button>
        ))}
      </div>
      {tab === "Activity log" ? (
        <Audit />
      ) : tab === "Owners" ? (
        <Owners />
      ) : tab === "Bulk schedule" ? (
        <Batch />
      ) : tab === "Analytics" ? (
        <Analytics />
      ) : tab === "Integrations" ? (
        <Integrations />
      ) : tab === "Payments" ? (
        <Refunds admin />
      ) : tab === "TMDB" ? (
        <Import />
      ) : tab === "Stock" ? (
        <InventoryEditor />
      ) : tab === "Layouts" ? (
        <ScreenEditor />
      ) : tab === "Overview" ? (
        <Overview />
      ) : tab === "Check-in" ? (
        <Gate />
      ) : (
        <Manage
          key={tab}
          kind={tab === "Cinemas" ? "theatres" : tab.toLowerCase()}
        />
      )}
    </>
  );
}
