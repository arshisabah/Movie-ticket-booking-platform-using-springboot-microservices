import { api } from "../api.js";
import { escapeHtml } from "../router.js";
import { dateOnly } from "../components/format.js";
import { paginationHtml, wirePagination } from "../components/pagination.js";
import { toast } from "../components/toast.js";
import { CERTIFICATES } from "../config.js";
import { adminTabsHtml, bindAdminTabs } from "../components/adminTabs.js";

export async function renderAdminMovies(container, { query }) {
  const state = { page: Number(query.page || 0), editing: null };
  await load(container, state);
}

async function load(container, state) {
  container.innerHTML = shell(state, null, true);
  bindAdminTabs(container);
  bindForm(container, state);

  try {
    const page = await api.listMovies({ page: state.page, size: 8, sort: "id,desc" });
    container.innerHTML = shell(state, page, false);
    bindAdminTabs(container);
    bindForm(container, state);
    wirePagination(container, (p) => load(container, { ...state, page: p }));
    bindRowActions(container, state);
  } catch (err) {
    container.innerHTML = shell(state, null, false, err.message);
    bindAdminTabs(container);
    bindForm(container, state);
  }
}

function bindRowActions(container, state) {
  container.querySelectorAll("[data-edit]").forEach((btn) =>
    btn.addEventListener("click", async () => {
      const movie = await api.getMovie(btn.dataset.edit);
      load(container, { ...state, editing: movie });
      window.scrollTo({ top: 0 });
    })
  );
  container.querySelectorAll("[data-delete]").forEach((btn) =>
    btn.addEventListener("click", async () => {
      if (!confirm("Delete this movie? This can't be undone.")) return;
      try {
        await api.deleteMovie(btn.dataset.delete);
        toast("Movie deleted");
        load(container, { ...state, editing: null });
      } catch (err) {
        toast(err.message, { type: "error" });
      }
    })
  );
}

function bindForm(container, state) {
  const form = container.querySelector("#movie-form");
  form?.addEventListener("submit", async (e) => {
    e.preventDefault();
    const fd = new FormData(form);
    const body = {
      title: fd.get("title").trim(),
      language: fd.get("language").trim(),
      genre: fd.get("genre").trim(),
      duration: Number(fd.get("duration")),
      certificate: fd.get("certificate"),
      releaseDate: fd.get("releaseDate"),
      description: fd.get("description").trim(),
      posterUrl: fd.get("posterUrl").trim(),
    };
    try {
      if (state.editing) {
        await api.updateMovie(state.editing.id, body);
        toast("Movie updated");
      } else {
        await api.createMovie(body);
        toast("Movie created");
      }
      load(container, { ...state, editing: null, page: 0 });
    } catch (err) {
      const detail = err.errors?.length ? `${err.message}: ${err.errors.join(", ")}` : err.message;
      container.querySelector("#form-error").textContent = detail;
    }
  });
  container.querySelector("#cancel-edit")?.addEventListener("click", () => load(container, { ...state, editing: null }));
}

function shell(state, page, loading, error) {
  const editing = state.editing;
  return `
    <div class="page">
      <div class="eyebrow">Back office</div>
      <h1>Admin</h1>
      ${adminTabsHtml("movies")}

      <div class="form-card" style="margin-bottom:28px;">
        <h3 style="margin-bottom:16px;">${editing ? `Edit &ldquo;${escapeHtml(editing.title)}&rdquo;` : "Add a movie"}</h3>
        <form id="movie-form" class="stack">
          <div class="form-grid">
            <div class="field">
              <label for="title">Title</label>
              <input id="title" name="title" value="${escapeHtml(editing?.title || "")}" required />
            </div>
            <div class="field">
              <label for="genre">Genre</label>
              <input id="genre" name="genre" value="${escapeHtml(editing?.genre || "")}" required />
            </div>
          </div>
          <div class="form-grid">
            <div class="field">
              <label for="language">Language</label>
              <input id="language" name="language" value="${escapeHtml(editing?.language || "")}" required />
            </div>
            <div class="field">
              <label for="duration">Duration (minutes)</label>
              <input id="duration" name="duration" type="number" min="1" max="600" value="${editing?.duration || ""}" required />
            </div>
          </div>
          <div class="form-grid">
            <div class="field">
              <label for="certificate">Certificate</label>
              <select id="certificate" name="certificate">
                ${CERTIFICATES.map((c) => `<option value="${c}" ${editing?.certificate === c ? "selected" : ""}>${c}</option>`).join("")}
              </select>
            </div>
            <div class="field">
              <label for="releaseDate">Release date</label>
              <input id="releaseDate" name="releaseDate" type="date" value="${editing?.releaseDate || ""}" required />
            </div>
          </div>
          <div class="field">
            <label for="posterUrl">Poster URL (optional)</label>
            <input id="posterUrl" name="posterUrl" value="${escapeHtml(editing?.posterUrl || "")}" placeholder="https://…" />
          </div>
          <div class="field">
            <label for="description">Description</label>
            <textarea id="description" name="description" rows="3">${escapeHtml(editing?.description || "")}</textarea>
          </div>
          <div id="form-error" class="field-error"></div>
          <div class="row">
            <button class="btn btn-primary" type="submit">${editing ? "Save changes" : "Create movie"}</button>
            ${editing ? `<button class="btn btn-ghost" type="button" id="cancel-edit">Cancel</button>` : ""}
          </div>
        </form>
      </div>

      ${error ? `<div class="empty-state"><h3>Couldn't load movies</h3><p>${escapeHtml(error)}</p></div>` : ""}
      ${loading ? `<div class="skeleton" style="height:220px;"></div>` : ""}
      ${!loading && !error ? renderTable(page) : ""}
    </div>
  `;
}

function renderTable(page) {
  if (!page || page.content.length === 0) {
    return `<div class="empty-state"><h3>No movies yet</h3><p>Add your first title above.</p></div>`;
  }
  return `
    <div class="panel" style="overflow-x:auto;">
      <table>
        <thead><tr><th>Title</th><th>Genre</th><th>Language</th><th>Cert.</th><th>Released</th><th></th></tr></thead>
        <tbody>
          ${page.content
            .map(
              (m) => `
            <tr>
              <td>${escapeHtml(m.title)}</td>
              <td>${escapeHtml(m.genre)}</td>
              <td>${escapeHtml(m.language)}</td>
              <td><span class="badge badge-neutral">${m.certificate}</span></td>
              <td class="mono">${dateOnly(m.releaseDate)}</td>
              <td class="table-actions">
                <button class="btn btn-ghost btn-sm" data-edit="${m.id}">Edit</button>
                <button class="btn btn-danger btn-sm" data-delete="${m.id}">Delete</button>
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
