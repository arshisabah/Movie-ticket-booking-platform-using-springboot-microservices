const http = require("http");
const fs = require("fs");
const path = require("path");
const { URL } = require("url");

const FRONTEND_ROOT = process.argv[2] || "/home/claude/bookmyshow-skeleton/bookmyshow/frontend";
const PORT = 5050;

// ---------------------------------------------------------------------
// Seed data — shapes match the real DTOs exactly (see each *Response.java)
// ---------------------------------------------------------------------
const movies = [
  { id: 1, title: "The Last Ember", language: "English", genre: "Drama", duration: 128, certificate: "UA", releaseDate: "2026-05-01", description: "A retired lighthouse keeper investigates a series of strange signals along a fog-bound coastline.", posterUrl: null },
  { id: 2, title: "Silver Static", language: "English", genre: "Sci-Fi", duration: 142, certificate: "UA", releaseDate: "2026-06-12", description: "Two rival engineers race to stabilize a failing orbital relay before it falls out of the sky.", posterUrl: null },
  { id: 3, title: "Midnight Ferry", language: "Hindi", genre: "Thriller", duration: 118, certificate: "A", releaseDate: "2026-04-20", description: "A night ferry crossing turns tense when the crew realizes one passenger never boarded — or never left.", posterUrl: null },
  { id: 4, title: "Glass Horizon", language: "English", genre: "Romance", duration: 105, certificate: "U", releaseDate: "2026-03-08", description: "Two architects rebuilding the same flooded town fall for each other one blueprint at a time.", posterUrl: null },
];

const screens = [
  { id: 1, theatreName: "Prime Cinemas", city: "Bengaluru", name: "Screen 1", screenType: "IMAX", totalSeats: 40 },
];

const todayIso = new Date();
const showTime1 = new Date(todayIso.getTime() + 3 * 60 * 60 * 1000);
const showTime2 = new Date(todayIso.getTime() + 6 * 60 * 60 * 1000);

const shows = [
  {
    id: 1, movieId: 1, movieTitle: movies[0].title, screenId: 1,
    theatreName: "Prime Cinemas", city: "Bengaluru",
    showTime: showTime1.toISOString(), endTime: new Date(showTime1.getTime() + 128 * 60000).toISOString(),
    basePrice: 220.0,
  },
  {
    id: 2, movieId: 1, movieTitle: movies[0].title, screenId: 1,
    theatreName: "Prime Cinemas", city: "Bengaluru",
    showTime: showTime2.toISOString(), endTime: new Date(showTime2.getTime() + 128 * 60000).toISOString(),
    basePrice: 260.0,
  },
];

function buildSeats(showId) {
  const rows = ["A", "B", "C", "D"];
  const perRow = 10;
  const seats = [];
  let id = 1;
  rows.forEach((row, rIdx) => {
    for (let n = 1; n <= perRow; n++) {
      const pos = rIdx / rows.length;
      const category = pos < 0.3 ? "STANDARD" : pos < 0.75 ? "PREMIUM" : "RECLINER";
      const price = category === "STANDARD" ? 220 : category === "PREMIUM" ? 308 : 396;
      seats.push({
        id: id++, showId, seatLabel: `${row}${n}`, rowLabel: row, seatNumber: n,
        category, price, status: "AVAILABLE",
      });
    }
  });
  // Sprinkle in some already-booked / locked seats for visual variety
  ["B3", "B4", "B5", "C7", "C8", "A1"].forEach((label) => {
    const s = seats.find((s) => s.seatLabel === label);
    if (s) s.status = label === "A1" ? "LOCKED" : "BOOKED";
  });
  return seats;
}
const seatsByShow = { 1: buildSeats(1), 2: buildSeats(2) };

const users = [
  { id: 1, name: "Demo User", email: "demo@marquee.test", phone: "9876543210", city: "Bengaluru", createdAt: new Date().toISOString(), password: "Password123" },
];

const bookings = [];
let nextBookingId = 1;

// ---------------------------------------------------------------------
// Envelope helpers
// ---------------------------------------------------------------------
function ok(data, message = "OK") {
  return { success: true, message, data, timestamp: new Date().toISOString() };
}
function fail(message, status, errors = []) {
  return { status, body: { success: false, message, errors, timestamp: new Date().toISOString() } };
}
function page(content, pageNumber, size) {
  const start = pageNumber * size;
  const slice = content.slice(start, start + size);
  return {
    content: slice, pageNumber, pageSize: size,
    totalElements: content.length,
    totalPages: Math.max(1, Math.ceil(content.length / size)),
    last: start + size >= content.length,
  };
}

function send(res, status, body) {
  const json = JSON.stringify(body);
  res.writeHead(status, { "Content-Type": "application/json", "Access-Control-Allow-Origin": "*" });
  res.end(json);
}

function readBody(req) {
  return new Promise((resolve) => {
    let data = "";
    req.on("data", (c) => (data += c));
    req.on("end", () => {
      try { resolve(data ? JSON.parse(data) : {}); } catch { resolve({}); }
    });
  });
}

// ---------------------------------------------------------------------
// API router
// ---------------------------------------------------------------------
async function handleApi(req, res, url) {
  const parts = url.pathname.replace(/^\/api\/v1\//, "").split("/").filter(Boolean);
  const q = url.searchParams;
  const pageNum = Number(q.get("page") || 0);
  const size = Number(q.get("size") || 12);

  // ---- movies ----
  if (parts[0] === "movies" && parts.length === 1 && req.method === "GET") {
    let list = movies;
    const title = q.get("title"); const genre = q.get("genre"); const language = q.get("language");
    if (title) list = list.filter((m) => m.title.toLowerCase().includes(title.toLowerCase()));
    if (genre) list = list.filter((m) => m.genre.toLowerCase().includes(genre.toLowerCase()));
    if (language) list = list.filter((m) => m.language.toLowerCase().includes(language.toLowerCase()));
    return send(res, 200, ok(page(list, pageNum, size)));
  }
  if (parts[0] === "movies" && parts.length === 2 && req.method === "GET") {
    const m = movies.find((m) => String(m.id) === parts[1]);
    if (!m) return send(res, 404, fail("Movie not found", 404).body);
    return send(res, 200, ok(m));
  }
  if (parts[0] === "movies" && req.method === "POST") {
    const body = await readBody(req);
    const created = { id: movies.length + 1, ...body };
    movies.push(created);
    return send(res, 201, ok(created, "Movie created"));
  }

  // ---- screens ----
  if (parts[0] === "screens" && parts.length === 1 && req.method === "GET") {
    return send(res, 200, ok(page(screens, pageNum, size)));
  }

  // ---- shows ----
  if (parts[0] === "shows" && parts.length === 1 && req.method === "GET") {
    let list = shows;
    const movieId = q.get("movieId");
    if (movieId) list = list.filter((s) => String(s.movieId) === movieId);
    return send(res, 200, ok(page(list, pageNum, size)));
  }
  if (parts[0] === "shows" && parts.length === 2 && req.method === "GET") {
    const s = shows.find((s) => String(s.id) === parts[1]);
    if (!s) return send(res, 404, fail("Show not found", 404).body);
    return send(res, 200, ok(s));
  }

  // ---- seats ----
  if (parts[0] === "seats" && parts[1] === "generate" && req.method === "POST") {
    return send(res, 201, ok({ generated: true }, "Seats generated"));
  }
  if (parts[0] === "seats" && parts.length === 1 && req.method === "GET") {
    const showId = Number(q.get("showId") || 1);
    const list = seatsByShow[showId] || [];
    return send(res, 200, ok(page(list, 0, 1000)));
  }
  if (parts[0] === "seats" && parts.length === 3 && parts[2] === "hold" && req.method === "POST") {
    return send(res, 200, ok({ id: Number(parts[1]), status: "LOCKED" }));
  }

  // ---- users ----
  if (parts[0] === "users" && parts[1] === "register" && req.method === "POST") {
    const body = await readBody(req);
    const created = { id: users.length + 1, ...body, createdAt: new Date().toISOString() };
    users.push(created);
    const { password, ...safe } = created;
    return send(res, 201, ok(safe, "Registered"));
  }
  if (parts[0] === "users" && parts[1] === "login" && req.method === "POST") {
    const body = await readBody(req);
    const u = users.find((u) => u.email === body.email) || users[0];
    const { password, ...safe } = u;
    return send(res, 200, ok(safe, "Logged in"));
  }
  if (parts[0] === "users" && parts.length === 2 && req.method === "GET") {
    const u = users.find((u) => String(u.id) === parts[1]) || users[0];
    const { password, ...safe } = u;
    return send(res, 200, ok(safe));
  }

  // ---- bookings ----
  if (parts[0] === "bookings" && parts.length === 1 && req.method === "POST") {
    const body = await readBody(req);
    const show = shows.find((s) => s.id === body.showId);
    const seatList = (seatsByShow[body.showId] || []).filter((s) => body.seatIds.includes(s.id));
    const total = seatList.reduce((sum, s) => sum + s.price, 0);
    const booking = {
      id: nextBookingId++, userId: body.userId, showId: body.showId,
      status: "CONFIRMED", totalAmount: total, idempotencyKey: body.idempotencyKey || null,
      seats: seatList.map((s) => ({ seatId: s.id, seatLabel: s.seatLabel, price: s.price })),
      paymentStatus: "SUCCESS", transactionRef: "TXN-" + Math.random().toString(36).slice(2, 10).toUpperCase(),
      createdAt: new Date().toISOString(), confirmedAt: new Date().toISOString(),
    };
    bookings.push(booking);
    return send(res, 201, ok(booking, "Booking processed"));
  }
  if (parts[0] === "bookings" && parts.length === 2 && req.method === "GET") {
    const b = bookings.find((b) => String(b.id) === parts[1]);
    if (!b) return send(res, 404, fail("Booking not found", 404).body);
    return send(res, 200, ok(b));
  }
  if (parts[0] === "bookings" && parts.length === 1 && req.method === "GET") {
    return send(res, 200, ok(page(bookings, 0, 20)));
  }

  return send(res, 404, fail("No mock handler for " + url.pathname, 404).body);
}

// ---------------------------------------------------------------------
// Static file serving for the frontend SPA
// ---------------------------------------------------------------------
const MIME = { ".html": "text/html", ".js": "text/javascript", ".css": "text/css", ".svg": "image/svg+xml", ".json": "application/json" };

function serveStatic(req, res, pathname) {
  let filePath = path.join(FRONTEND_ROOT, pathname === "/" ? "/index.html" : pathname);
  if (!filePath.startsWith(FRONTEND_ROOT)) { res.writeHead(403); return res.end(); }
  fs.readFile(filePath, (err, data) => {
    if (err) { res.writeHead(404); return res.end("not found"); }
    const ext = path.extname(filePath);
    res.writeHead(200, { "Content-Type": MIME[ext] || "application/octet-stream" });
    res.end(data);
  });
}

const server = http.createServer(async (req, res) => {
  const url = new URL(req.url, `http://localhost:${PORT}`);
  if (url.pathname.startsWith("/api/v1/")) {
    try { await handleApi(req, res, url); }
    catch (e) { send(res, 500, fail(e.message, 500).body); }
    return;
  }
  serveStatic(req, res, url.pathname);
});

server.listen(PORT, () => console.log(`mock server on http://localhost:${PORT}`));
