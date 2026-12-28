"use client";
import { useState, useEffect } from "react";
import { api } from "@/lib/api";

export function useLoad(path) {
  const [result, set] = useState({}),
    [key, reload] = useState(0);
  useEffect(() => {
    if (!path) return;
    let live = true;
    set({ path });
    api(path)
      .then((data) => live && set({ path, data }))
      .catch((e) => live && set({ path, error: e.message }));
    return () => {
      live = false;
    };
  }, [path, key]);
  return {
    ...(result.path === path ? result : {}),
    reload: () => reload((k) => k + 1),
  };
}
