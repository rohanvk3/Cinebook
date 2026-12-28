import { api, base, request } from "@/lib/api";

const showPath = (id) => "/public/shows/" + id;
const ticketPath = (id) => "/bookings/" + id;
const holdPath = (id) => "/holds/" + id;

export const bookingApi = {
  showPath,
  seatMap: (id) => api(showPath(id) + "/seat-map"),
  seatUpdates: (id) => new EventSource(base + showPath(id) + "/events"),
  hold: (id, seats, layout) =>
    api("/shows/" + id + "/holds", "POST", { seats, layout }),
  update: (id, items, code) => api(holdPath(id), "PUT", { items, code }),
  confirm: (id, proof) =>
    api(holdPath(id) + "/confirm", "POST", proof || undefined),
  release: (id) => api(holdPath(id), "DELETE"),
  cancel: (id) => api(ticketPath(id) + "/cancel", "POST"),
  ticketPath,
  ticket: (id) => api(ticketPath(id)),
  email: (id) => api(ticketPath(id) + "/email", "POST"),
  download: (id, format) => request(ticketPath(id) + "/" + format),
  historyPath: "/bookings",
  pagePath: (page, status, search) =>
    "/bookings/page?" + new URLSearchParams({ page, size: 10, status, search }),
};
