import { api } from "@/lib/api";
import { authApi } from "./auth";

export async function loadCatalog(identityRequest = authApi.identity()) {
  const [movies, venues, google, otp, identity] = await Promise.all([
    api("/public/movies"),
    api("/public/theatres"),
    api("/public/google"),
    api("/public/otp/enabled"),
    identityRequest,
  ]);
  return { movies, venues, google, otp, identity };
}

export const catalogApi = {
  cityShowsPath: (city) => "/public/shows?city=" + encodeURIComponent(city),
  movieShowsPath: (id, city) =>
    "/public/shows?movie=" + id + "&city=" + encodeURIComponent(city),
  cinemaShowsPath: (id) => "/public/shows?theatre=" + id,
  reviewsPath: (id) => "/public/movies/" + id + "/reviews",
  review: (id, review) => api("/movies/" + id + "/review", "PUT", review),
  favouritesPath: "/favourites",
  setFavourite: (id, active) =>
    api("/favourites/" + id, active ? "PUT" : "DELETE"),
  saved: () => api("/saved"),
  setSaved: (id, active) => api("/saved/" + id, active ? "PUT" : "DELETE"),
};
