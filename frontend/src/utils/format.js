export const date = (s, opts = { day: "numeric", month: "short" }) =>
  new Date(s).toLocaleString("en-IN", { timeZone: "Asia/Kolkata", ...opts });
export const time = (s) =>
  date(s, { hour: "numeric", minute: "2-digit", hour12: true });
export const when = (s) =>
  date(s, { weekday: "short", day: "numeric", month: "short" }) +
  " · " +
  time(s);
export const runtime = (n) => Math.floor(n / 60) + "h " + (n % 60) + "m";
export const day = (s) =>
  date(s, { day: "numeric", month: "short", year: "numeric" });
export const rupees = (n) => "₹" + Number(n).toLocaleString("en-IN");
export const unique = (x) => [...new Set(x)];
export const find = (items, id) => items.find((i) => i.id === Number(id));
export const status = (t) =>
  t.cancelled
    ? "Cancelled"
    : t.admitted
      ? "Checked in"
      : !t.confirmed
        ? Date.parse(t.expires) <= Date.now()
          ? "Expired"
          : "On hold"
        : Date.parse(t.starts) < Date.now()
          ? "Past"
          : "Confirmed";
