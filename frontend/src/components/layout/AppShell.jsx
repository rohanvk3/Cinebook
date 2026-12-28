"use client";
import { useEffect, useRef } from "react";
import { X } from "lucide-react";
import { useApp } from "@/providers/AppContext";
import Navbar from "./Navbar";
import Footer from "./Footer";
import CityPicker from "./CityPicker";
import CatalogSearch from "./CatalogSearch";
import SignInOptions from "@/features/auth/SignInOptions";
import { Skeleton } from "@/components/ui/Skeleton";
import { Spinner } from "@/components/ui/Progress";
import { State } from "@/components/ui/State";

export default function AppShell({ children }) {
  const { modal, open, operation, toast, notify, catalog, problem } = useApp();
  const dialog = useRef(null);
  useEffect(() => {
    if (modal) dialog.current?.showModal();
    else dialog.current?.close();
  }, [modal]);
  const progress = operation.endsWith("…") && (
    <div className="activity">
      <Spinner label={operation} />
    </div>
  );
  const feedback = toast && (
    <button className="toast" role="alert" onClick={() => notify("")}>
      {toast}
      <X size={16} />
    </button>
  );
  return (
    <>
      <Navbar />{" "}
      <main className="wrap">
        {catalog ? (
          children
        ) : !problem ? (
          <Skeleton />
        ) : (
          <State
            label="Finding movies near you…"
            error={problem}
            reload={() => location.reload()}
          />
        )}
      </main>
      <Footer />{" "}
      {!modal && (
        <>
          {progress}
          {feedback}
        </>
      )}
      <dialog
        ref={dialog}
        onCancel={() => open("")}
        onClick={(e) => {
          if (e.target === dialog.current) open("");
        }}
      >
        <div className="dialoginner">
          <button
            className="round float-right"
            onClick={() => open("")}
            aria-label="Close"
          >
            <X size={17} />
          </button>

          {modal === "city" ? (
            <CityPicker />
          ) : modal === "search" ? (
            <CatalogSearch />
          ) : modal ? (
            <SignInOptions />
          ) : null}
          {modal && (
            <>
              {progress}
              {feedback}
            </>
          )}
        </div>
      </dialog>
    </>
  );
}
