"use client";
import { useState } from "react";
import { useRouter } from "next/navigation";
import { finishGoogle } from "@/services/managedLogin";
import { renew } from "@/lib/api";
import { authApi } from "@/services/auth";
import { catalogApi } from "@/services/catalog";

export function useSession({ run, notify, login }) {
  const [me, user] = useState(null);
  const [saved, save] = useState([]);
  const router = useRouter();
  async function identify() {
    const [profile, watchlist] = await Promise.all([
      authApi.profile(),
      catalogApi.saved(),
    ]);
    user(profile);
    save(watchlist);
  }
  async function restore(identityRequest) {
    if (new URLSearchParams(location.search).has("cine_login")) {
      try {
        await finishGoogle(identityRequest);
      } catch (error) {
        notify(error.message || "Sign-in failed. Please try again.");
      }
    }
    const hash = location.hash;
    if (hash.startsWith("#session=")) {
      history.replaceState(null, "", "/");
      if (!(await renew(hash.slice(9))))
        notify("Sign-in expired. Please try again.");
      const back = sessionStorage.getItem("return");
      sessionStorage.removeItem("return");
      if (back?.startsWith("/") && !back.startsWith("//")) router.replace(back);
    }
    if (hash === "#failed") {
      history.replaceState(null, "", "/");
      notify("Google sign-in failed. Use your email or try another account.");
    }
    if (sessionStorage.jwt) await identify();
  }
  function toggle(id) {
    if (!me) return login();
    const exists = saved.includes(id);
    run(async () => {
      await catalogApi.setSaved(id, !exists);
      save(exists ? saved.filter((i) => i !== id) : [...saved, id]);
      notify(exists ? "Removed from saved movies" : "Saved to your watchlist");
    });
  }
  function signout(everywhere = false, stayOnPage = false) {
    run("signout", async () => {
      await authApi.logout(everywhere);
      sessionStorage.removeItem("jwt");
      save([]);
      user(null);
      if (!stayOnPage) router.push("/");
    });
  }
  return { me, user, saved, toggle, identify, restore, signout };
}
