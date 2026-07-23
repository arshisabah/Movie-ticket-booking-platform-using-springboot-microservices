import { API_BASE } from "./config.js";

export class ApiError extends Error {
  constructor(message, status, errors) {
    super(message);
    this.status = status;
    this.errors = errors || [];
  }
}

async function request(method, path, body) {
  let res;
  try {
    res = await fetch(`${API_BASE}${path}`, {
      method,
      headers: body ? { "Content-Type": "application/json" } : undefined,
      body: body ? JSON.stringify(body) : undefined,
    });
  } catch (networkErr) {
    throw new ApiError(
      "Can't reach the server. Check that the API Gateway is running on " + API_BASE,
      0
    );
  }

  // 204 No Content
  if (res.status === 204) return null;

  let payload = null;
  try {
    payload = await res.json();
  } catch (_) {
    // non-JSON body (e.g. gateway circuit-breaker fallback)
  }

  if (!res.ok || (payload && payload.success === false)) {
    const message =
      (payload && payload.message) || `Request failed (${res.status})`;
    throw new ApiError(message, res.status, payload && payload.errors);
  }

  return payload ? payload.data : null;
}

const get = (path) => request("GET", path);
const post = (path, body) => request("POST", path, body ?? {});
const put = (path, body) => request("PUT", path, body ?? {});
const del = (path) => request("DELETE", path);

function toQuery(params = {}) {
  const usp = new URLSearchParams();
  Object.entries(params).forEach(([k, v]) => {
    if (v !== undefined && v !== null && v !== "") usp.set(k, v);
  });
  const qs = usp.toString();
  return qs ? `?${qs}` : "";
}

export const api = {
  // ---- users ----
  register: (body) => post("/users/register", body),
  login: (body) => post("/users/login", body),
  getUser: (id) => get(`/users/${id}`),
  updateUser: (id, body) => put(`/users/${id}`, body),

  // ---- movies ----
  listMovies: (params) => get(`/movies${toQuery(params)}`),
  getMovie: (id) => get(`/movies/${id}`),
  createMovie: (body) => post("/movies", body),
  updateMovie: (id, body) => put(`/movies/${id}`, body),
  deleteMovie: (id) => del(`/movies/${id}`),

  // ---- screens ----
  listScreens: (params) => get(`/screens${toQuery(params)}`),
  getScreen: (id) => get(`/screens/${id}`),
  createScreen: (body) => post("/screens", body),
  updateScreen: (id, body) => put(`/screens/${id}`, body),
  deleteScreen: (id) => del(`/screens/${id}`),

  // ---- shows ----
  listShows: (params) => get(`/shows${toQuery(params)}`),
  getShow: (id) => get(`/shows/${id}`),
  createShow: (body) => post("/shows", body),
  updateShow: (id, body) => put(`/shows/${id}`, body),
  deleteShow: (id) => del(`/shows/${id}`),

  // ---- seats ----
  generateSeats: (showId) => post("/seats/generate", { showId }),
  listSeats: (params) => get(`/seats${toQuery(params)}`),
  holdSeat: (id) => post(`/seats/${id}/hold`),
  releaseSeat: (id) => post(`/seats/${id}/release`),
  confirmSeat: (id) => post(`/seats/${id}/confirm`),

  // ---- bookings ----
  createBooking: (body) => post("/bookings", body),
  getBooking: (id) => get(`/bookings/${id}`),
  listBookings: (params) => get(`/bookings${toQuery(params)}`),
};
