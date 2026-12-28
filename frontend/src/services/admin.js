import { api } from "@/lib/api";

const syncPath = "/admin/tmdb/sync";
const layoutPath = (venue, screen) => "/admin/layouts/" + venue + "/" + screen;
const stockPath = (venue) => "/admin/stock/" + venue;

export const adminApi = {
  overviewPath: "/admin/overview",
  analyticsPath: (days, site) =>
    "/admin/analytics?days=" + days + (site ? "&theatre=" + site : ""),
  auditPath: (failures, before) =>
    "/admin/audit?failures=" + failures + (before ? "&before=" + before : ""),
  ownersPath: "/admin/owners",
  assignOwner: (data) => api("/admin/owners", "POST", data),
  revokeOwner: (id) => api("/admin/owners/" + id, "DELETE"),
  integrationsPath: "/admin/integrations",
  webhookPath: "/admin/razorpay/webhook",
  checkIntegrations: () => api("/admin/integrations/check", "POST"),
  inspect: (id) => api("/admin/tickets/" + id),
  admit: (id) => api("/admin/tickets/" + id + "/admit", "POST"),
  save: (kind, id, data) =>
    api("/admin/" + kind + (id ? "/" + id : ""), id ? "PUT" : "POST", data),
  remove: (kind, id) => api("/admin/" + kind + "/" + id, "DELETE"),
  publishBatch: (data) => api("/admin/shows/batch", "POST", data),
  layoutPath,
  updateLayout: (venue, screen, layout) =>
    api(layoutPath(venue, screen), "PUT", { layout }),
  stockPath,
  updateStock: (venue, id, item) =>
    api(stockPath(venue) + "/" + id, "PUT", item),
};

export const tmdbApi = {
  syncPath,
  status: () => api(syncPath),
  sync: () => api(syncPath, "POST"),
  schedule: (enabled) => api(syncPath + "?enabled=" + enabled, "PUT"),
  search: (q) => api("/admin/tmdb/search?q=" + encodeURIComponent(q)),
  add: (id) => api("/admin/tmdb/" + id, "POST"),
  refreshCast: (id) => api("/admin/tmdb/" + id + "/portraits", "POST"),
};
