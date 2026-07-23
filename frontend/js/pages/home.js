import { api } from "../api.js";
import { escapeHtml } from "../router.js";
import { paginationHtml, wirePagination } from "../components/pagination.js";
import { uiState } from "../store.js";
import { CITIES } from "../config.js";

export async function renderHome(container, { query }) {
  const state = {
    title: query.title || "",
    genre: query.genre || "",
    language: query.language || "",
    page: Number(query.page || 0),
  };

  await load(container, state);
}

async function load(container, state) {
  container.innerHTML = shell(state, null, true);
  bindStaticControls(container, state);

  try {
    const page = await api.listMovies({
      title: state.title || undefined,
      genre: state.genre || undefined,
      language: state.language || undefined,
      page: state.page,
      size: 12,
      sort: "releaseDate,desc",
    });
    container.innerHTML = shell(state, page, false);
    bindStaticControls(container, state);
    wirePagination(container, (p) => load(container, { ...state, page: p }));
  } catch (err) {
    container.innerHTML = shell(state, null, false, err.message);
    bindStaticControls(container, state);
  }
}

function bindStaticControls(container, state) {
  const form = container.querySelector("#search-form");
  form?.addEventListener("submit", (e) => {
    e.preventDefault();
    const fd = new FormData(form);
    load(container, {
      title: fd.get("title")?.trim() || "",
      genre: fd.get("genre") || "",
      language: fd.get("language") || "",
      page: 0,
    });
  });
  const citySelect = container.querySelector("#city-select");
  citySelect?.addEventListener("change", () => uiState.setCity(citySelect.value));
}

function shell(state, page, loading, error) {
  return `
    <div class="page">
      <div class="row-between" style="margin-bottom:24px;">
        <div>
          <div class="eyebrow">Now Showing</div>
          <h1>Pick a movie, any movie</h1>
        </div>
        <div class="field" style="min-width:180px;">
          <label for="city-select">Browsing city</label>
          <select id="city-select">
            ${CITIES.map((c) => `<option value="${c}" ${c === uiState.browseCity ? "selected" : ""}>${c}</option>`).join("")}
          </select>
        </div>
      </div>

      <form id="search-form" class="panel row" style="margin-bottom:28px; flex-wrap:wrap;">
        <div class="field" style="flex:2; min-width:200px;">
          <label for="f-title">Search by title</label>
          <input id="f-title" name="title" placeholder="e.g. Interstellar" value="${escapeHtml(state.title)}" />
        </div>
        <div class="field" style="flex:1; min-width:140px;">
          <label for="f-genre">Genre</label>
          <input id="f-genre" name="genre" placeholder="Sci-Fi" value="${escapeHtml(state.genre)}" />
        </div>
        <div class="field" style="flex:1; min-width:140px;">
          <label for="f-language">Language</label>
          <input id="f-language" name="language" placeholder="English" value="${escapeHtml(state.language)}" />
        </div>
        <div class="field" style="justify-content:flex-end;">
          <label>&nbsp;</label>
          <button class="btn btn-primary" type="submit">Search</button>
        </div>
      </form>

      ${error ? `<div class="empty-state"><h3>Couldn't load movies</h3><p>${escapeHtml(error)}</p></div>` : ""}
      ${loading ? cardSkeletons() : ""}
      ${!loading && !error ? renderResults(page) : ""}
    </div>
  `;
}

function cardSkeletons() {
  return `<div class="grid grid-cards">${Array.from({ length: 8 })
    .map(() => `<div class="skeleton" style="height:300px;"></div>`)
    .join("")}</div>`;
}

function renderResults(page) {
  if (!page || page.content.length === 0) {
    return `<div class="empty-state"><h3>No movies match that search</h3><p>Try clearing a filter or check back soon — new titles are added often.</p></div>`;
  }
  return `
    <div class="grid grid-cards">
      ${page.content.map(movieCard).join("")}
    </div>
    ${paginationHtml(page)}
  `;
}

function movieCard(m) {
  return `
    <a class="movie-card" href="#/movies/${m.id}">
      <div class="movie-poster">
        ${m.posterUrl ? `<img src="${escapeHtml(m.posterUrl)}" alt="${escapeHtml(m.title)}" loading="lazy" />` : initials(m.title)}
        <span class="cert-badge">${escapeHtml(m.certificate || "UA")}</span>
      </div>
      <div class="movie-card-body">
        <div class="movie-title">${escapeHtml(m.title)}</div>
        <div class="movie-meta">${escapeHtml(m.genre || "")} &middot; ${escapeHtml(m.language || "")}</div>
        <div class="movie-meta mono">${m.duration ? m.duration + " min" : ""}</div>
      </div>
    </a>
  `;
}

function initials(title = "") {
  return (title.trim()[0] || "?").toUpperCase();
}
