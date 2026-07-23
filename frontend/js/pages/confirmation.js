import { api } from "../api.js";
import { escapeHtml } from "../router.js";
import { dateTime, money, statusBadgeClass } from "../components/format.js";

export async function renderConfirmation(container, { params }) {
  container.innerHTML = `<div class="page"><div class="skeleton" style="height:360px;border-radius:20px;"></div></div>`;

  let booking, show;
  try {
    booking = await api.getBooking(params.bookingId);
    show = await api.getShow(booking.showId).catch(() => null);
  } catch (err) {
    container.innerHTML = `<div class="page"><div class="empty-state"><h3>Couldn't find that booking</h3><p>${escapeHtml(err.message)}</p><a class="btn btn-primary" href="#/">Back home</a></div></div>`;
    return;
  }

  const isConfirmed = booking.status === "CONFIRMED";

  container.innerHTML = `
    <div class="page">
      <div class="confirm-ticket">
        <div style="text-align:center; margin-bottom:22px;">
          <div class="eyebrow" style="color:${isConfirmed ? "var(--reel)" : "var(--marquee)"};">
            ${isConfirmed ? "Booking confirmed" : "Payment declined"}
          </div>
          <h1>${isConfirmed ? "You're all set" : "That didn't go through"}</h1>
          <p>${isConfirmed ? "Your seats are booked. Show this ticket at the counter." : "Your seats were released. No charge was made — try booking again."}</p>
        </div>

        <div class="ticket">
          <div class="ticket-main">
            <h3 style="margin-bottom:2px;">${escapeHtml(show?.movieTitle || "Booking #" + booking.id)}</h3>
            ${show ? `<p style="margin-bottom:14px;">${escapeHtml(show.theatreName)}, ${escapeHtml(show.city)} &middot; ${dateTime(show.showTime)}</p>` : ""}
            <hr class="divider" />
            <div class="row-between" style="margin-top:12px;">
              <span style="color:var(--mist); font-size:.8rem;">Seats</span>
              <span class="mono">${booking.seats.map((s) => s.seatLabel).join(", ")}</span>
            </div>
            <div class="row-between" style="margin-top:8px;">
              <span style="color:var(--mist); font-size:.8rem;">Total paid</span>
              <span class="mono">${isConfirmed ? money(booking.totalAmount) : "₹0 (declined)"}</span>
            </div>
            <div class="row-between" style="margin-top:8px;">
              <span style="color:var(--mist); font-size:.8rem;">Status</span>
              <span class="badge ${statusBadgeClass(booking.status)}">${booking.status}</span>
            </div>
          </div>
          <div class="ticket-stub">
            <div class="ticket-perforation"></div>
            <div class="qr-fake"></div>
            <span class="stub-label">Booking Ref</span>
            <span class="confirm-code mono" style="font-size:.95rem;">#${booking.id}</span>
          </div>
        </div>

        <div class="row" style="justify-content:center; margin-top:26px; gap:12px;">
          <a class="btn btn-ghost" href="#/">Browse more movies</a>
          <a class="btn btn-primary" href="#/my-bookings">Go to My Bookings</a>
        </div>
      </div>
    </div>
  `;
}
