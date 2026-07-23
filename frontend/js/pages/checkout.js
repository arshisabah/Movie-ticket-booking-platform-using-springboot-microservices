import { api } from "../api.js";
import { escapeHtml, navigate } from "../router.js";
import { dateTime, money } from "../components/format.js";
import { bookingDraft, auth } from "../store.js";
import { toast } from "../components/toast.js";

export async function renderCheckout(container) {
  if (!auth.isLoggedIn) {
    navigate("/login");
    return;
  }
  if (!bookingDraft.showId || bookingDraft.seatIds.length === 0) {
    container.innerHTML = `
      <div class="page">
        <div class="empty-state">
          <h3>No seats selected</h3>
          <p>Pick a show and some seats first, then come back here to pay.</p>
          <a class="btn btn-primary" href="#/">Browse movies</a>
        </div>
      </div>`;
    return;
  }

  paint(container, false);
}

function paint(container, isPaying) {
  const { show, seats } = bookingDraft;
  const total = seats.reduce((sum, s) => sum + Number(s.price), 0);

  container.innerHTML = `
    <div class="page page-narrow">
      <div class="eyebrow">Checkout</div>
      <h1>Confirm & pay</h1>

      <div class="ticket" style="margin-bottom:22px;">
        <div class="ticket-main">
          <h3 style="margin-bottom:4px;">${escapeHtml(show.movieTitle)}</h3>
          <p style="margin-bottom:14px;">${escapeHtml(show.theatreName)}, ${escapeHtml(show.city)} &middot; ${dateTime(show.showTime)}</p>
          <hr class="divider" />
          <div class="stack" style="gap:8px; margin-top:10px;">
            ${seats
              .map(
                (s) => `
              <div class="row-between">
                <span class="mono">${escapeHtml(s.seatLabel)} <span style="color:var(--mist); font-size:.78rem;">(${s.category})</span></span>
                <span class="mono">${money(s.price)}</span>
              </div>`
              )
              .join("")}
          </div>
        </div>
        <div class="ticket-stub">
          <div class="ticket-perforation"></div>
          <span class="stub-label">Total</span>
          <span class="stub-value">${money(total)}</span>
          <span class="stub-label">${seats.length} seat${seats.length > 1 ? "s" : ""}</span>
        </div>
      </div>

      <div class="panel">
        <h3>Payment</h3>
        <p>This is a simulated payment for demo purposes — no card details required. Some payments are randomly declined to demonstrate the booking-service's failure path.</p>
        <button class="btn btn-primary btn-block" id="pay-btn" ${isPaying ? "disabled" : ""}>
          ${isPaying ? "Processing payment…" : `Pay ${money(total)}`}
        </button>
        <button class="btn btn-ghost btn-block" id="back-btn" style="margin-top:10px;" ${isPaying ? "disabled" : ""}>Back to seat selection</button>
      </div>
    </div>
  `;

  container.querySelector("#back-btn")?.addEventListener("click", () => {
    navigate(`/shows/${show.id}/seats`);
  });

  container.querySelector("#pay-btn")?.addEventListener("click", async () => {
    paint(container, true);
    try {
      const booking = await api.createBooking({
        userId: auth.current.id,
        showId: bookingDraft.showId,
        seatIds: bookingDraft.seatIds,
        idempotencyKey: cryptoRandomId(),
      });
      bookingDraft.clear();
      navigate(`/confirmation/${booking.id}`);
    } catch (err) {
      toast(err.message || "Payment failed — please try again", { type: "error" });
      paint(container, false);
      if (err.status === 409 || err.status === 404) {
        // A seat was taken elsewhere, or the show/user disappeared — send them back to re-pick.
        setTimeout(() => navigate(`/shows/${bookingDraft.showId}/seats`), 1200);
      }
    }
  });
}

function cryptoRandomId() {
  if (window.crypto?.randomUUID) return window.crypto.randomUUID();
  return "idem-" + Math.random().toString(36).slice(2) + Date.now();
}
