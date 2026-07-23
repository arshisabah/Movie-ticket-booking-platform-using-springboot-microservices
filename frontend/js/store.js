const SESSION_KEY = "marquee.session";

function readSession() {
  try {
    return JSON.parse(localStorage.getItem(SESSION_KEY) || "null");
  } catch (_) {
    return null;
  }
}

let session = readSession();
const listeners = new Set();

function notify() {
  listeners.forEach((fn) => fn(session));
}

export const auth = {
  get current() {
    return session;
  },
  get isLoggedIn() {
    return !!session;
  },
  login(user) {
    session = { id: user.id, name: user.name, email: user.email, city: user.city };
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    notify();
  },
  logout() {
    session = null;
    localStorage.removeItem(SESSION_KEY);
    notify();
  },
  updateProfile(patch) {
    if (!session) return;
    session = { ...session, ...patch };
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    notify();
  },
  onChange(fn) {
    listeners.add(fn);
    return () => listeners.delete(fn);
  },
};

// Transient booking-flow selection — lives only for the current tab session,
// carries the picked show + seats from the seat map into checkout.
export const bookingDraft = {
  showId: null,
  show: null,
  seatIds: [],
  seats: [],
  set(patch) {
    Object.assign(this, patch);
  },
  clear() {
    this.showId = null;
    this.show = null;
    this.seatIds = [];
    this.seats = [];
  },
};

export const uiState = {
  browseCity: localStorage.getItem("marquee.city") || "Bengaluru",
  setCity(city) {
    this.browseCity = city;
    localStorage.setItem("marquee.city", city);
  },
};
