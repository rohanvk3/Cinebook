// An opt-in local calendar event. An exported event is independent of later ticket changes.
const stamp = (date) =>
  new Date(date)
    .toISOString()
    .replace(/[-:]/g, "")
    .replace(/\.\d+Z/, "Z");
function clean(value) {
  return String(value)
    .replace(/\\/g, "\\\\")
    .replace(/[\r\n]+/g, " ")
    .replace(/[;,]/g, (x) => "\\" + x);
}
export function calendar(t) {
  const lines = [
    "BEGIN:VCALENDAR",
    "VERSION:2.0",
    "PRODID:-//CineBook//Show reminders//EN",
    "BEGIN:VEVENT",
    "UID:" + t.id + "@cinebook.local",
    "DTSTAMP:" + stamp(Date.now()),
    "DTSTART:" + stamp(t.starts),
    "DTEND:" + stamp(Date.parse(t.starts) + t.minutes * 60000),
    "SUMMARY:" + clean(t.title),
    "LOCATION:" + clean([t.name, t.address, t.city].filter(Boolean).join(", ")),
    "DESCRIPTION:" + clean("Screen " + t.screen + " • Seats " + t.seats),
    "BEGIN:VALARM",
    "TRIGGER:-PT1H",
    "ACTION:DISPLAY",
    "DESCRIPTION:Your movie starts in an hour",
    "END:VALARM",
    "END:VEVENT",
    "END:VCALENDAR",
    "",
  ];
  const text = lines
    .map((line) => {
      let bytes = 0,
        result = "";
      for (const c of line) {
        const n = new TextEncoder().encode(c).length;
        if (bytes + n > 75) {
          result += "\r\n ";
          bytes = 1;
        }
        bytes += n;
        result += c;
      }
      return result;
    })
    .join("\r\n");
  const a = document.createElement("a");
  a.href = URL.createObjectURL(
    new Blob([text], { type: "text/calendar;charset=utf-8" }),
  );
  a.download = "CineBook-" + t.id + ".ics";
  a.click();
  setTimeout(() => URL.revokeObjectURL(a.href), 15000);
}
