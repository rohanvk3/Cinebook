export const apiOrigin =
  process.env.NEXT_PUBLIC_SAME_ORIGIN === "1"
    ? ""
    : (process.env.NEXT_PUBLIC_API_ORIGIN ?? "http://localhost:8080");
export const base = apiOrigin + "/api";

// A page can issue several requests together. Share a single rotation across them.
const rotations = new Map();
function sessionId(token) {
  try {
    return JSON.parse(
      atob(token.split(".")[1].replaceAll("-", "+").replaceAll("_", "/")),
    ).sid;
  } catch {
    return null;
  }
}
export async function renew(sid, previous) {
  if (!sid) return false;
  if (!rotations.has(sid)) {
    const operation = (async () => {
      const res = await fetch(base + "/public/session/refresh", {
        method: "POST",
        credentials: "include",
        cache: "no-store",
        headers: { "X-CineBook-Session": sid },
        signal: AbortSignal.timeout(15000),
      });
      if (res.status === 401 || res.status === 400) return false;
      if (!res.ok)
        throw Error("Unable to renew this session. Try again shortly.");
      const data = await res.json();
      if (
        data.session !== sid ||
        (previous && sessionStorage.getItem("jwt") !== previous)
      )
        return false;
      sessionStorage.setItem("jwt", data.token);
      return true;
    })().finally(() => rotations.delete(sid));
    rotations.set(sid, operation);
  }
  return rotations.get(sid);
}

export async function request(path, method = "GET", body) {
  const token = path.startsWith("/public/")
    ? null
    : sessionStorage.getItem("jwt");
  const send = (access) =>
    fetch(base + path, {
      method,
      cache: "no-store",
      credentials: "include",
      signal: AbortSignal.timeout(25000),
      headers: {
        ...(body ? { "Content-Type": "application/json" } : {}),
        ...(access ? { Authorization: "Bearer " + access } : {}),
      },
      body: JSON.stringify(body),
    });
  let res = await send(token);
  if (res.status === 401 && token) {
    const sid = sessionId(token);
    if (sessionStorage.getItem("jwt") === token) await renew(sid, token);
    const latest = sessionStorage.getItem("jwt");
    if (sid && latest && latest !== token && sessionId(latest) === sid)
      res = await send(latest);
    if (
      res.status === 401 &&
      sessionStorage.getItem("jwt") === latest &&
      (latest === token || (sid && sessionId(latest) === sid))
    ) {
      sessionStorage.removeItem("jwt");
      const staff = ["/admin", "/owner"].includes(location.pathname);
      location.replace(staff ? location.pathname : "/");
    }
  }
  return res;
}

export async function api(path, method = "GET", body) {
  const response = await request(path, method, body);
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    const delay = response.headers.get("Retry-After");
    if (response.status === 429 && delay)
      throw Error("Too many requests. Retry in " + delay + " seconds.");
    throw Error(
      data?.message ||
        {
          401: "Please sign in",
          403: "Access denied",
          409: "Seat unavailable. Try a different selection.",
        }[response.status] ||
        "Check your entries and try again.",
    );
  }
  return data;
}
