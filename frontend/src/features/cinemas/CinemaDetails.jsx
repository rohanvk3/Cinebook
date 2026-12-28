"use client";
import { useDetailId } from "@/hooks/useDetailId";
import MapLink from "./MapLink";
import CinemaPhoto from "./CinemaPhoto";
import Schedule from "@/features/cinemas/Schedule";
import { useApp } from "@/providers/AppContext";
import { Back } from "@/components/ui/Back";
import { State } from "@/components/ui/State";
import { find } from "@/utils/format";
export default function Cinema() {
  const t = find(useApp().venues, useDetailId());
  return t ? (
    <>
      <Back href="/cinemas">Cinemas</Back>
      <div className="venueHeader">
        <CinemaPhoto id={t.id} />
        <div>
          <h1>{t.name}</h1>
          <p>{[t.address, t.city].filter(Boolean).join(", ")}</p>
          <MapLink venue={t} />
        </div>
      </div>
      <Schedule theatre={t} />
    </>
  ) : (
    <State error="Cinema not found" />
  );
}
