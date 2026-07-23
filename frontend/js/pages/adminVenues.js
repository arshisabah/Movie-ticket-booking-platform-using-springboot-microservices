import { api } from "../api.js";
import { escapeHtml } from "../router.js";
import { dateTime, money } from "../components/format.js";
import { paginationHtml, wirePagination } from "../components/pagination.js";
import { toast } from "../components/toast.js";
import { SCREEN_TYPES, CITIES } from "../config.js";
import { adminTabsHtml } from "../components/adminTabs.js";

export async function renderAdminVenues(container, { query }) {
  const sub = query.sub === "shows" ? "shows" : "screens";
  await (sub === "shows" ? loadShows(container, { page: 0, editing: null }) : loadScreens(container, { page: 0, editing: null }));
}

/* ================= SCREENS ================= */

async function loadScreens(container, state) {
  container.innerHTML = frame("screens", screenForm(state.editing), null, true);
  bindSubTabs(container);
  bindScreenForm(container, state);
  try {
    const page = await api.listScreens({ page: state.page, size: 8, sort: "id,desc" });
    container.innerHTML = frame("screens", screenForm(state.editing), screenTable(page), false);
    bindSubTabs(container);
    bindScreenForm(container, state);
    wirePagination(container, (p) => loadScreens(container, { ...state, page: p }));
    bindScreenRowActions(container, state);
  } catch (err) {
    container.innerHTML = frame("screens", screenForm(state.editing), null, false, err.message);
    bindSubTabs(container);
    bindScreenForm(container, state);
  }
}

function screenForm(editing) {
  return `
    <form id="screen-form" class="stack">
      <div class="form-grid">
        <div class="field">
          <label for="s-name">Screen name</label>
          <input id="s-name" name="name" value="${escapeHtml(editing?.name || "")}" placeholder="Screen 1" required />
        </div>
        <div class="field">
          <label for="s-theatre">Theatre name</label>
          <input id="s-theatre" name="theatreName" value="${escapeHtml(editing?.theatreName || "")}" placeholder="Cineplex Central" required />
        </div>
      </div>
      <div class="form-grid">
        <div class="field">
          <label for="s-city">City</label>
          <select id="s-city" name="city">
            ${CITIES.map((c) => `<option value="${c}" ${editing?.city === c ? "selected" : ""}>${c}</option>`).join("")}
          </select>
        </div>
        <div class="field">
          <label for="s-type">Screen type</label>
          <select id="s-type" name="screenType">
            ${SCREEN_TYPES.map((t) => `<option value="${t}" ${editing?.screenType === t ? "selected" : ""}>${t}</option>`).join("")}
          </select>
        </div>
      </div>
      <div class="field">
        <label for="s-seats">Total seats</label>
        <input id="s-seats" name="totalSeats" type="number" min="1" max="2000" value="${editing?.totalSeats || ""}" required />
      </div>
      <div id="form-error" class="field-error"></div>
      <div class="row">
        <button class="btn btn-primary" type="submit">${editing ? "Save changes" : "Create screen"}</button>
        ${editing ? `<button class="btn btn-ghost" type="button" id="cancel-edit">Cancel</button>` : ""}
      </div>
    </form>
  `;
}

function bindScreenForm(container, state) {
  const form = container.querySelector("#screen-form");
  form?.addEventListener("submit", async (e) => {
    e.preventDefault();
    const fd = new FormData(form);
    const body = {
      name: fd.get("name").trim(),
      theatreName: fd.get("theatreName").trim(),
      city: fd.get("city"),
      totalSeats: Number(fd.get("totalSeats")),
      screenType: fd.get("screenType"),
    };
    try {
      if (state.editing) {
        await api.updateScreen(state.editing.id, body);
        toast("Screen updated");
      } else {
        await api.createScreen(body);
        toast("Screen created");
      }
      loadScreens(container, { page: 0, editing: null });
    } catch (err) {
      const detail = err.errors?.length ? `${err.message}: ${err.errors.join(", ")}` : err.message;
      container.querySelector("#form-error").textContent = detail;
    }
  });
  container.querySelector("#cancel-edit")?.addEventListener("click", () => loadScreens(container, { ...state, editing: null }));
}

function bindScreenRowActions(container, state) {
  container.querySelectorAll("[data-edit]").forEach((btn) =>
    btn.addEventListener("click", async () => {
      const screen = await api.getScreen(btn.dataset.edit);
      loadScreens(container, { ...state, editing: screen });
      window.scrollTo({ top: 0 });
    })
  );
  container.querySelectorAll("[data-delete]").forEach((btn) =>
    btn.addEventListener("click", async () => {
      if (!confirm("Delete this screen? This can't be undone.")) return;
      try {
        await api.deleteScreen(btn.dataset.delete);
        toast("Screen deleted");
        loadScreens(container, { page: 0, editing: null });
      } catch (err) {
        toast(err.message, { type: "error" });
      }
    })
  );
}

function screenTable(page) {
  if (!page || page.content.length === 0) return `<div class="empty-state"><h3>No screens yet</h3><p>Add your first screen above.</p></div>`;
  return `
    <div class="panel" style="overflow-x:auto;">
      <table>
        <thead><tr><th>Screen</th><th>Theatre</th><th>City</th><th>Type</th><th>Seats</th><th></th></tr></thead>
        <tbody>
          ${page.content
            .map(
              (s) => `
            <tr>
              <td>${escapeHtml(s.name)}</td>
              <td>${escapeHtml(s.theatreName)}</td>
              <td>${escapeHtml(s.city)}</td>
              <td><span class="badge badge-neutral">${s.screenType}</span></td>
              <td class="mono">${s.totalSeats}</td>
              <td class="table-actions">
                <button class="btn btn-ghost btn-sm" data-edit="${s.id}">Edit</button>
                <button class="btn btn-danger btn-sm" data-delete="${s.id}">Delete</button>
              </td>
            </tr>`
            )
            .join("")}
        </tbody>
      </table>
    </div>
    ${paginationHtml(page)}
  `;
}

/* ================= SHOWS ================= */

async function loadShows(container, state) {
  container.innerHTML = frame("shows", `<div class="skeleton" style="height:220px;"></div>`, null, true);
  bindSubTabs(container);
  try {
    const [moviesPage, screensPage, showsPage] = await Promise.all([
      api.listMovies({ size: 100, sort: "title,asc" }),
      api.listScreens({ size: 100, sort: "theatreName,asc" }),
      api.listShows({ page: state.page, size: 8, sort: "showTime,desc" }),
    ]);
    container.innerHTML = frame(
      "shows",
      showForm(state.editing, moviesPage.content, screensPage.content),
      showTable(showsPage),
      false
    );
    bindSubTabs(container);
    bindShowForm(container, state, moviesPage.content, screensPage.content);
    wirePagination(container, (p) => loadShows(container, { ...state, page: p }));
    bindShowRowActions(container, state);
  } catch (err) {
    container.innerHTML = frame("shows", `<div class="empty-state"><h3>Couldn't load form data</h3><p>${escapeHtml(err.message)}</p></div>`, null, false, err.message);
    bindSubTabs(container);
  }
}

function showForm(editing, movies, screens) {
  const toLocalInput = (iso) => (iso ? iso.slice(0, 16) : "");
  return `
    <form id="show-form" class="stack">
      <div class="form-grid">
        <div class="field">
          <label for="sh-movie">Movie</label>
          <select id="sh-movie" name="movieId" required>
            <option value="">Select a movie&hellip;</option>
            ${movies.map((m) => `<option value="${m.id}" ${editing?.movieId === m.id ? "selected" : ""}>${escapeHtml(m.title)}</option>`).join("")}
          </select>
        </div>
        <div class="field">
          <label for="sh-screen">Screen</label>
          <select id="sh-screen" name="screenId" required>
            <option value="">Select a screen&hellip;</option>
            ${screens.map((s) => `<option value="${s.id}" ${editing?.screenId === s.id ? "selected" : ""}>${escapeHtml(s.theatreName)} — ${escapeHtml(s.name)} (${escapeHtml(s.city)})</option>`).join("")}
          </select>
        </div>
      </div>
      <div class="form-grid">
        <div class="field">
          <label for="sh-time">Show time</label>
          <input id="sh-time" name="showTime" type="datetime-local" value="${toLocalInput(editing?.showTime)}" required />
        </div>
        <div class="field">
          <label for="sh-price">Base price (&#8377;)</label>
          <input id="sh-price" name="basePrice" type="number" min="1" step="0.01" value="${editing?.basePrice || ""}" required />
        </div>
      </div>
      <div id="form-error" class="field-error"></div>
      <div class="row">
        <button class="btn btn-primary" type="submit">${editing ? "Save changes" : "Schedule show"}</button>
        ${editing ? `<button class="btn btn-ghost" type="button" id="cancel-edit">Cancel</button>` : ""}
      </div>
    </form>
  `;
}

function bindShowForm(container, state, movies, screens) {
  const form = container.querySelector("#show-form");
  form?.addEventListener("submit", async (e) => {
    e.preventDefault();
    const fd = new FormData(form);
    const body = {
      movieId: Number(fd.get("movieId")),
      screenId: Number(fd.get("screenId")),
      showTime: fd.get("showTime"),
      basePrice: Number(fd.get("basePrice")),
    };
    try {
      if (state.editing) {
        await api.updateShow(state.editing.id, body);
        toast("Show updated");
      } else {
        await api.createShow(body);
        toast("Show scheduled");
      }
      loadShows(container, { page: 0, editing: null });
    } catch (err) {
      const detail = err.errors?.length ? `${err.message}: ${err.errors.join(", ")}` : err.message;
      container.querySelector("#form-error").textContent = detail;
    }
  });
  container.querySelector("#cancel-edit")?.addEventListener("click", () => loadShows(container, { ...state, editing: null }));
}

function bindShowRowActions(container, state) {
  container.querySelectorAll("[data-edit]").forEach((btn) =>
    btn.addEventListener("click", async () => {
      const show = await api.getShow(btn.dataset.edit);
      loadShows(container, { ...state, editing: show });
      window.scrollTo({ top: 0 });
    })
  );
  container.querySelectorAll("[data-delete]").forEach((btn) =>
    btn.addEventListener("click", async () => {
      if (!confirm("Cancel this show? This can't be undone.")) return;
      try {
        await api.deleteShow(btn.dataset.delete);
        toast("Show cancelled");
        loadShows(container, { page: 0, editing: null });
      } catch (err) {
        toast(err.message, { type: "error" });
      }
    })
  );
}

function showTable(page) {
  if (!page || page.content.length === 0) return `<div class="empty-state"><h3>No shows scheduled yet</h3><p>Schedule your first show above.</p></div>`;
  return `
    <div class="panel" style="overflow-x:auto;">
      <table>
        <thead><tr><th>Movie</th><th>Theatre</th><th>City</th><th>Show time</th><th>Base price</th><th></th></tr></thead>
        <tbody>
          ${page.content
            .map(
              (s) => `
            <tr>
              <td>${escapeHtml(s.movieTitle)}</td>
              <td>${escapeHtml(s.theatreName)}</td>
              <td>${escapeHtml(s.city)}</td>
              <td class="mono">${dateTime(s.showTime)}</td>
              <td class="mono">${money(s.basePrice)}</td>
              <td class="table-actions">
                <button class="btn btn-ghost btn-sm" data-edit="${s.id}">Edit</button>
                <button class="btn btn-danger btn-sm" data-delete="${s.id}">Cancel</button>
              </td>
            </tr>`
            )
            .join("")}
        </tbody>
      </table>
    </div>
    ${paginationHtml(page)}
  `;
}

/* ================= shared frame ================= */

function bindSubTabs(container) {
  container.querySelectorAll("[data-subtab]").forEach((tab) =>
    tab.addEventListener("click", () => {
      // Changing the hash re-enters renderAdminVenues via the router, which
      // reads ?sub= and loads the right list — no need to render twice here.
      window.location.hash = `/admin/venues?sub=${tab.dataset.subtab}`;
    })
  );
}

function frame(activeSub, formHtml, tableHtml, loading, error) {
  return `
    <div class="page">
      <div class="eyebrow">Back office</div>
      <h1>Admin</h1>
      ${adminTabsHtml("venues")}

      <div class="tabs" style="margin-bottom:24px;">
        <button type="button" class="tab ${activeSub === "screens" ? "active" : ""}" data-subtab="screens">Screens</button>
        <button type="button" class="tab ${activeSub === "shows" ? "active" : ""}" data-subtab="shows">Shows</button>
      </div>

      <div class="form-card" style="margin-bottom:28px;">
        <h3 style="margin-bottom:16px;">${activeSub === "screens" ? "Add / edit a screen" : "Schedule a show"}</h3>
        ${formHtml}
      </div>

      ${error ? `<div class="empty-state"><h3>Something went wrong</h3><p>${escapeHtml(error)}</p></div>` : ""}
      ${loading ? `<div class="skeleton" style="height:220px;"></div>` : ""}
      ${!loading && tableHtml ? tableHtml : ""}
    </div>
  `;
}
