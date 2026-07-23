import { api } from "../api.js";
import { escapeHtml } from "../router.js";
import { dateTime, money, statusBadgeClass } from "../components/format.js";

export async function renderBookingDetails(container, { params }) {
  container.innerHTML = `<div class="page"><div class="skeleton" style="height:320px;border-radius:20px;"></div></div>`;

  let booking, show;
  try {
    booking = await api.getBooking(params.id);
    show = await api.getShow(booking.showId).catch(() => null);
  } catch (err) {
    container.innerHTML = `<div class="page"><div class="empty-state"><h3>Booking not found</h3><p>${escapeHtml(err.message)}</p><a class="btn btn-primary" href="#/my-bookings">Back to My Bookings</a></div></div>`;
    return;
  }

  container.innerHTML = `
    <div class="page page-narrow">
      <a href="#/my-bookings" class="mono" style="font-size:.82rem; color:var(--mist); text-decoration:none;">&larr; My Bookings</a>
      <div class="row-between" style="margin:8px 0 22px;">
        <h1 style="margin:0;">Booking #${booking.id}</h1>
        <span class="badge ${statusBadgeClass(booking.status)}">${booking.status}</span>
      </div>

      <div class="ticket" style="margin-bottom:22px;">
        <div class="ticket-main">
          <h3 style="margin-bottom:4px;">${escapeHtml(show?.movieTitle || "Show #" + booking.showId)}</h3>
          ${show ? `<p style="margin-bottom:14px;">${escapeHtml(show.theatreName)}, ${escapeHtml(show.city)} &middot; ${dateTime(show.showTime)}</p>` : ""}
          <hr class="divider" />
          <div class="stack" style="gap:8px; margin-top:12px;">
            ${booking.seats
              .map(
                (s) => `
              <div class="row-between">
                <span class="mono">${escapeHtml(s.seatLabel)}</span>
                <span class="mono">${money(s.price)}</span>
              </div>`
              )
              .join("")}
          </div>
        </div>
        <div class="ticket-stub">
          <div class="ticket-perforation"></div>
          <span class="stub-label">Total</span>
          <span class="stub-value">${money(booking.totalAmount)}</span>
        </div>
      </div>

      <div class="panel">
        <div class="row-between"><span style="color:var(--mist); font-size:.85rem;">Payment status</span><span class="badge ${statusBadgeClass(booking.paymentStatus)}">${booking.paymentStatus || "—"}</span></div>
        <div class="row-between" style="margin-top:10px;"><span style="color:var(--mist); font-size:.85rem;">Transaction ref</span><span class="mono">${escapeHtml(booking.transactionRef || "—")}</span></div>
        <div class="row-between" style="margin-top:10px;"><span style="color:var(--mist); font-size:.85rem;">Booked at</span><span class="mono">${dateTime(booking.createdAt)}</span></div>
        ${booking.confirmedAt ? `<div class="row-between" style="margin-top:10px;"><span style="color:var(--mist); font-size:.85rem;">Confirmed at</span><span class="mono">${dateTime(booking.confirmedAt)}</span></div>` : ""}
      </div>
    </div>
  `;
}
