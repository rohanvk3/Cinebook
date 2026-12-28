import { api } from "@/lib/api";

export const paymentsApi = {
  order: (id) => api("/holds/" + id + "/order", "POST"),
  simulateFailure: (id) => api("/holds/" + id + "/simulate-failure", "POST"),
  refundsPath: (admin) => (admin ? "/admin/refunds" : "/refunds"),
  paymentsPath: "/admin/payments",
  retryRefund: (id) => api("/admin/refunds/" + id + "/retry", "POST"),
};
