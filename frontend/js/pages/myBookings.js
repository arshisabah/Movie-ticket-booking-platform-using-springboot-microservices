import { api } from "../api.js";
import { escapeHtml } from "../router.js";
import { dateTime, money, statusBadgeClass } from "../components/format.js";
import { paginationHtml, wirePagination } from "../components/pagination.js";
import { auth } from "../store.js";

export async function renderMyBookings(container, { query }) {
  const state = { status: query.status || "", page: Number(query.page || 0) };
  await load(container, state);
}

async function load(container, state) {
  container.innerHTML = shell(state, null, true);
  bindFilters(container, state);

  try {
    const page = await api.listBookings({
      userId: auth.current.id,
      status: state.status || undefined,
      page: state.page,
      size: 8,
      sort: "createdAt,desc",
    });
    container.innerHTML = shell(state, page, false);
    bindFilters(container, state);
    wirePagination(container, (p) => load(container, { ...state, page: p }));
  } catch (err) {
    container.innerHTML = shell(state, null, false, err.message);
    bindFilters(container, state);
  }
}

function bindFilters(container, state) {
  container.querySelector("#status-filter")?.addEventListener("change", (e) => {
    load(container, { ...state, status: e.target.value, page: 0 });
  });
}

function shell(state, page, loading, error) {
  return `
    <div class="page">
      <div class="row-between" style="margin-bottom:22px;">
        <div>
          <div class="eyebrow">Your history</div>
          <h1>My Bookings</h1>
        </div>
        <div class="field" style="min-width:180px;">
          <label for="status-filter">Status</label>
          <select id="status-filter">
            <option value="" ${!state.status ? "selected" : ""}>All</option>
            <option value="CONFIRMED" ${state.status === "CONFIRMED" ? "selected" : ""}>Confirmed</option>
            <option value="FAILED" ${state.status === "FAILED" ? "selected" : ""}>Failed</option>
            <option value="INITIATED" ${state.status === "INITIATED" ? "selected" : ""}>Initiated</option>
          </select>
        </div>
      </div>
      ${error ? `<div class="empty-state"><h3>Couldn't load bookings</h3><p>${escapeHtml(error)}</p></div>` : ""}
      ${loading ? `<div class="stack">${Array.from({ length: 3 }).map(() => `<div class="skeleton" style="height:90px;"></div>`).join("")}</div>` : ""}
      ${!loading && !error ? renderList(page) : ""}
    </div>
  `;
}

function renderList(page) {
  if (!page || page.content.length === 0) {
    return `<div class="empty-state"><h3>No bookings yet</h3><p>Once you book a show, it'll show up here.</p><a class="btn btn-primary" href="#/">Browse movies</a></div>`;
  }
  return `
    <div class="stack">
      ${page.content
        .map(
          (b) => `
        <a class="ticket" style="text-decoration:none;" href="#/bookings/${b.id}">
          <div class="ticket-main">
            <div class="row-between">
              <h3 style="margin:0;">Booking #${b.id}</h3>
              <span class="badge ${statusBadgeClass(b.status)}">${b.status}</span>
            </div>
            <p style="margin:8px 0 0;">Show #${b.showId} &middot; ${b.seats.length} seat${b.seats.length > 1 ? "s" : ""} &middot; ${dateTime(b.createdAt)}</p>
          </div>
          <div class="ticket-stub">
            <div class="ticket-perforation"></div>
            <span class="stub-label">Amount</span>
            <span class="stub-value">${money(b.totalAmount)}</span>
          </div>
        </a>
      `
        )
        .join("")}
    </div>
    ${paginationHtml(page)}
  `;
}
