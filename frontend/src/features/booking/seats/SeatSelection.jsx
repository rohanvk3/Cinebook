"use client";
import { detailLink } from "@/lib/links";
import { useDetailId } from "@/hooks/useDetailId";
import { useState } from "react";
import { useLoad } from "@/hooks/useLoad";
import { useApp } from "@/providers/AppContext";
import { Back } from "@/components/ui/Back";
import { State } from "@/components/ui/State";
import { bookingApi } from "@/services/booking";
import { rupees } from "@/utils/format";
import { BOOKING_FEE } from "@/constants/booking";
import { useSeatSelection } from "./useSeatSelection";
import SeatMap from "./SeatMap";
import SeatPicker from "./SeatPicker";
import SeatSummary from "./SeatSummary";

export default function SeatSelection() {
  const id = useDetailId();
  return <Screening key={id} id={id} />;
}

function Screening({ id }) {
  const req = useLoad(bookingApi.showPath(id));
  const show = req.data;
  const selection = useSeatSelection(id, show);
  const { layout, occupied, live, selected, total, setSelected } = selection;
  const { busy } = useApp();
  const [zoomed, setZoomed] = useState(false);
  if (!show) return <State {...req} label="Loading seats…" />;
  const capacity = layout.replace(/[^1WC]/g, "").length;
  return (
    <>
      <Back href={detailLink("movies", show.movie) + "#shows"}>
        Other showtimes
      </Back>
      <div className="between">
        <h1>Choose seats</h1>
        <span className="row text-xs font-bold">
          <i className={live && occupied ? "signal" : "signal off"} />
          {live && occupied ? "Live availability" : "Refreshing"}
        </span>
      </div>
      <p className="screenDetails">
        {show.name} · Screen {show.screen} · {show.format} · {capacity} seats
      </p>
      <div className="split mt-6">
        <div className="panel auditorium">
          <SeatPicker
            show={show}
            selection={selection}
            zoomed={zoomed}
            setZoomed={setZoomed}
          />
          <SeatMap show={show} selection={selection} zoomed={zoomed} />
          {selected.length > 0 && (
            <div className="selectionStrip between">
              <b>
                {selected.join(", ")} ·{" "}
                {rupees(total + selected.length * BOOKING_FEE)}
              </b>
              <button
                className="link"
                disabled={busy}
                onClick={() => setSelected([])}
              >
                Clear
              </button>
            </div>
          )}
        </div>

        <SeatSummary show={show} selection={selection} />
      </div>
    </>
  );
}
