"use client";
import { useState, useEffect, useRef } from "react";
import { usePathname } from "next/navigation";
import { Context } from "./AppContext";
import { useOperation } from "@/hooks/useOperation";
import { useSession } from "@/hooks/useSession";
import { loadCatalog } from "@/services/catalog";
import { DEFAULT_CITY } from "@/constants/app";
import { unique } from "@/utils/format";

export default function AppProvider({ children }) {
  const [catalog, setCatalog] = useState(null);
  const [city, setCity] = useState(DEFAULT_CITY);
  const [modal, open] = useState("");
  const [problem, setProblem] = useState("");
  const path = usePathname();
  const operation = useOperation();
  const login = () => open("login");
  const { restore, ...session } = useSession({ ...operation, login });
  const started = useRef(false);
  const movies = catalog?.movies || [],
    venues = catalog?.venues || [],
    cities = unique(venues.map((t) => t.city));
  const local = movies.filter((m) => m.cities.split("|").includes(city)),
    cinemas = venues.filter((v) => v.city === city);

  async function refresh() {
    setCatalog(await loadCatalog());
  }
  useEffect(() => {
    // Consume a managed sign-in callback once, including in development Strict Mode.
    if (started.current) return;
    started.current = true;
    async function init() {
      try {
        setCity(localStorage.city || DEFAULT_CITY);
        await restore();
        await refresh();
      } catch (e) {
        setProblem(
          process.env.NEXT_PUBLIC_CINEBOOK_EXPORT === "1"
            ? "The service is waking up. Please retry in a moment."
            : "Cannot reach CineBook. Check that Spring Boot is running on port 8080.",
        );
      }
    }

    init();
  }, []);
  useEffect(() => {
    if (catalog && cities.length && !cities.includes(city)) setCity(cities[0]);
  }, [catalog]);

  useEffect(() => {
    open("");
  }, [path]);
  return (
    <Context.Provider
      value={{
        ...operation,
        ...session,
        movies,
        venues,
        local,
        cinemas,
        city,
        cities,
        setCity,
        modal,
        open,
        problem,
        catalog,
        refresh,
        login,
        changeCity: () => open("city"),
      }}
    >
      {children}
    </Context.Provider>
  );
}
