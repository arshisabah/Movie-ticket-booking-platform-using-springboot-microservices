const { chromium } = require("playwright");
const path = require("path");
const fs = require("fs");

const BASE = "http://localhost:5050";
const OUT_DIR = process.argv[2] || "/home/claude/screenshots";
fs.mkdirSync(OUT_DIR, { recursive: true });

(async () => {
  const browser = await chromium.launch();
  const context = await browser.newContext({ viewport: { width: 1440, height: 900 } });

  await context.addInitScript(() => {
    window.MARQUEE_API_BASE = "http://localhost:5050/api/v1";
  });

  const page = await context.newPage();

  async function shot(name) {
    await page.waitForTimeout(400);
    await page.screenshot({ path: path.join(OUT_DIR, name), fullPage: false });
    console.log("captured", name);
  }

  // 1. Home / Now Showing
  await page.goto(`${BASE}/#/`, { waitUntil: "networkidle" });
  await shot("01-home-now-showing.png");

  // 2. Login (do this early so the whole booking flow works in one pass)
  await page.goto(`${BASE}/#/login`, { waitUntil: "networkidle" });
  await shot("02-login.png");
  await page.fill("#email", "demo@marquee.test");
  await page.fill("#password", "Password123");
  await page.click("button[type=submit]");
  await page.waitForLoadState("networkidle");

  // 3. Movie details (with showtimes)
  await page.goto(`${BASE}/#/movies/1`, { waitUntil: "networkidle" });
  await shot("03-movie-details.png");

  // 4. Seat selection
  await page.click("[data-book-show] >> nth=0");
  await page.waitForLoadState("networkidle");
  for (let i = 0; i < 3; i++) {
    const seat = await page.$(".seat.seat-available");
    if (seat) await seat.click();
    await page.waitForTimeout(150);
  }
  await shot("04-seat-selection.png");

  // 5. Checkout
  await page.click("#continue-btn");
  await page.waitForLoadState("networkidle");
  await shot("05-checkout.png");

  // 6. Confirmation (complete the mock payment)
  await page.click("#pay-btn");
  await page.waitForTimeout(1200);
  await shot("06-confirmation.png");

  // 7. My Bookings
  await page.goto(`${BASE}/#/my-bookings`, { waitUntil: "networkidle" });
  await shot("07-my-bookings.png");

  // 8. Admin — Movies
  await page.goto(`${BASE}/#/admin/movies`, { waitUntil: "networkidle" });
  await shot("08-admin-movies.png");

  await browser.close();
})().catch((err) => {
  console.error("SCREENSHOT SCRIPT FAILED:", err);
  process.exit(1);
});
