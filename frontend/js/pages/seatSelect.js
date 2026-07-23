import { api } from "../api.js";
import { escapeHtml, navigate } from "../router.js";
import { dateTime, money } from "../components/format.js";
import { bookingDraft, auth } from "../store.js";
import { toast } from "../components/toast.js";

export async function renderSeatSelect(container, { params }) {
  const showId = params.id;
  container.innerHTML = `<div class="page"><div class="skeleton" style="height:420px;border-radius:20px;"></div></div>`;

  let show, seats;
  try {
    show = await api.getShow(showId);
    seats = await ensureSeats(showId);
  } catch (err) {
    container.innerHTML = `<div class="page"><div class="empty-state"><h3>Couldn't load this show</h3><p>${escapeHtml(err.message)}</p><a class="btn btn-primary" href="#/">Back to Now Showing</a></div></div>`;
    return;
  }

  const selected = new Set(bookingDraft.showId === Number(showId) ? bookingDraft.seatIds : []);
  paint(container, show, seats, selected);
}

async function ensureSeats(showId) {
  let page = await api.listSeats({ showId, size: 1000, sort: "rowLabel,asc" });
  if (!page.content || page.content.length === 0) {
    try {
      await api.generateSeats(Number(showId));
    } catch (err) {
      // A 409 here just means another request already generated the map — fine, re-fetch.
      if (err.status !== 409) throw err;
    }
    page = await api.listSeats({ showId, size: 1000, sort: "rowLabel,asc" });
  }
  return page.content;
}

function paint(container, show, seats, selected) {
  const rows = groupByRow(seats);
  const selectedSeats = seats.filter((s) => selected.has(s.id));
  const total = selectedSeats.reduce((sum, s) => sum + Number(s.price), 0);

  container.innerHTML = `
    <div class="page">
      <div class="row-between" style="margin-bottom:6px;">
        <div>
          <div class="eyebrow">${escapeHtml(show.movieTitle)}</div>
          <h1>Choose your seats</h1>
        </div>
        <div style="text-align:right;">
          <div class="mono" style="color:var(--paper); font-weight:700;">${escapeHtml(show.theatreName)}</div>
          <div style="color:var(--mist); font-size:.85rem;">${escapeHtml(show.city)} &middot; ${dateTime(show.showTime)}</div>
        </div>
      </div>

      <div class="screen-arc-wrap">
        <div class="screen-arc"><span class="screen-arc-label">Screen this way</span></div>
      </div>

      <div class="seat-map">
        ${Object.entries(rows)
          .map(
            ([row, rowSeats]) => `
          <div class="seat-row">
            <span class="seat-row-label">${escapeHtml(row)}</span>
            ${rowSeats
              .sort((a, b) => a.seatNumber - b.seatNumber)
              .map((s) => seatButton(s, selected.has(s.id)))
              .join("")}
          </div>
        `
          )
          .join("")}
      </div>

      <div class="seat-legend">
        <span><span class="swatch" style="background:rgba(63,167,107,.5);border:1px solid var(--reel);"></span>Available</span>
        <span><span class="swatch" style="background:var(--bulb);"></span>Selected</span>
        <span><span class="swatch" style="background:rgba(242,184,7,.4);border:1px solid var(--bulb);"></span>Held by someone</span>
        <span><span class="swatch" style="background:rgba(232,72,59,.4);border:1px solid var(--marquee-dim);"></span>Booked</span>
      </div>

      <div class="summary-bar">
        <div>
          <div style="font-size:.78rem; color:var(--mist); text-transform:uppercase; letter-spacing:.05em;">Selected seats</div>
          <div class="mono" id="selected-seat-labels" style="color:var(--paper);">${selectedSeats.length ? selectedSeats.map((s) => s.seatLabel).join(", ") : "None yet"}</div>
        </div>
        <span class="spacer"></span>
        <div class="summary-total" id="summary-total">${money(total)}</div>
        <button class="btn btn-primary" id="continue-btn" ${selectedSeats.length ? "" : "disabled"}>Continue &rarr;</button>
      </div>
    </div>
  `;

  container.querySelectorAll(".seat[data-seat-id]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const id = Number(btn.dataset.seatId);
      const status = btn.dataset.status;
      if (status !== "AVAILABLE" && !selected.has(id)) return;
      if (selected.has(id)) selected.delete(id);
      else selected.add(id);
      paint(container, show, seats, selected);
    });
  });

  container.querySelector("#continue-btn")?.addEventListener("click", () => {
    if (!auth.isLoggedIn) {
      toast("Sign in to continue booking", { type: "error" });
      navigate("/login");
      return;
    }
    bookingDraft.set({
      showId: Number(show.id),
      show,
      seatIds: [...selected],
      seats: seats.filter((s) => selected.has(s.id)),
    });
    navigate("/checkout");
  });
}

function seatButton(seat, isSelected) {
  const statusClass =
    seat.status === "BOOKED" ? "seat-booked" : seat.status === "LOCKED" ? "seat-locked" : "seat-available";
  const cls = isSelected ? "seat seat-selected" : `seat ${statusClass}`;
  const disabled = seat.status !== "AVAILABLE" && !isSelected;
  return `<button type="button" class="${cls}" data-seat-id="${seat.id}" data-status="${seat.status}" title="${seat.seatLabel} &middot; ${seat.category} &middot; ${money(seat.price)}" ${disabled ? "tabindex=\"-1\"" : ""}>${seat.seatNumber}</button>`;
}

function groupByRow(seats) {
  return seats.reduce((acc, s) => {
    (acc[s.rowLabel] ||= []).push(s);
    return acc;
  }, {});
}
