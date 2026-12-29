import { api, apiOrigin } from "@/lib/api";

export const authApi = {
  profile: () => api("/me"),
  updateAvatar: (avatar) => api("/me/avatar", "PUT", { avatar }),
  updateProfile: (name) => api("/me", "PUT", { name }),
  identity: () => api("/public/identity"),
  googleUrl: apiOrigin + "/oauth2/authorization/google",
  exchange: (session, assertion) =>
    api("/public/identity/session", "POST", { session, assertion }),
  sendCode: (email, purpose) =>
    api("/public/otp/request", "POST", { email, purpose }),
  verifyCode: (registration, form) =>
    api(registration ? "/public/register" : "/public/otp/verify", "POST", form),
  staffLogin: (admin, credentials) =>
    api(
      admin ? "/public/admin-login" : "/public/owner-login",
      "POST",
      credentials,
    ),
  logout: (everywhere) =>
    api(
      everywhere === true ? "/session/logout-all" : "/session/logout",
      "POST",
    ),
};
