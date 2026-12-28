import { authApi } from "@/services/auth";

let instance;
export async function provider(url) {
  if (!instance) {
    const { createAuthClient } = await import("@neon/auth");
    instance ??= createAuthClient(url);
  }
  return instance;
}

export async function startGoogle(url) {
  const auth = await provider(url);
  const callback = new URL(
    location.pathname + location.search,
    location.origin,
  );
  const state = crypto.randomUUID();
  callback.searchParams.set("cine_login", state);
  sessionStorage.setItem("cineLogin", state);
  const result = await auth.signIn.social({
    provider: "google",
    callbackURL: callback.toString(),
  });
  if (result.error)
    throw Error("Google sign-in could not start. Try an email code.");
}

export async function finishGoogle() {
  const page = new URL(location.href);
  const state = page.searchParams.get("cine_login");
  if (!state) return false;
  const pending = sessionStorage.getItem("cineLogin");
  sessionStorage.removeItem("cineLogin");
  try {
    if (pending !== state || page.searchParams.has("error"))
      throw Error("Google sign-in was cancelled. Try again.");
    const { url } = await authApi.identity();
    if (!url) throw Error("Sign-in is not configured.");
    await exchange(await provider(url));
    return true;
  } finally {
    for (const key of [
      "cine_login",
      "neon_auth_session_verifier",
      "error",
      "error_description",
    ])
      page.searchParams.delete(key);
    history.replaceState(
      history.state,
      "",
      page.pathname + page.search + page.hash,
    );
  }
}

export async function exchange(auth) {
  const { data, error } = await auth.getSession();
  if (error || !data?.session?.id)
    throw Error(
      "Could not start your session. Allow cookies for sign-in and try again.",
    );
  // Request a fresh signed assertion for the current provider session.
  // Some browsers only expose the JWT returned with getSession.
  const fresh = await auth
    .token({ fetchOptions: { retry: 0 } })
    .catch(() => null);
  const assertion = [fresh?.data?.token, data.session.token].find(
    (token) =>
      typeof token === "string" &&
      token.startsWith("eyJ") &&
      token.split(".").length === 3,
  );
  if (!assertion)
    throw Error("Could not verify your session. Please sign in again.");
  const result = await authApi.exchange(data.session.id, assertion);
  sessionStorage.setItem("jwt", result.token);
  // CineBook owns the rotating session from here. The provider proof is single-use.
  await auth.signOut().catch(() => {});
}
