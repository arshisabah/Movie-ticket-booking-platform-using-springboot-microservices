import { api } from "../api.js";
import { escapeHtml, navigate } from "../router.js";
import { dateOnly, timeOnly, money } from "../components/format.js";
import { uiState, bookingDraft } from "../store.js";
import { CITIES } from "../config.js";
import { nextSevenDays } from "../components/format.js";

export async function renderMovieDetails(container, { params }) {
  const movieId = params.id;
  const days = nextSevenDays();
  const state = { city: uiState.browseCity, date: days[0] };

  container.innerHTML = loadingShell();

  let movie;
  try {
    movie = await api.getMovie(movieId);
  } catch (err) {
    container.innerHTML = `<div class="page"><div class="empty-state"><h3>Movie not found</h3><p>${escapeHtml(err.message)}</p><a class="btn btn-primary" href="#/">Back to Now Showing</a></div></div>`;
    return;
  }

  await renderShell(container, movie, state, days);
}

function loadingShell() {
  return `<div class="page"><div class="skeleton" style="height:320px;border-radius:20px;"></div></div>`;
}

async function renderShell(container, movie, state, days) {
  container.innerHTML = layout(movie, state, days, null, true);
  bindControls(container, movie, state, days);
  try {
    const showsPage = await api.listShows({ movieId: movie.id, city: state.city, date: state.date, size: 50, sort: "showTime,asc" });
    container.innerHTML = layout(movie, state, days, showsPage, false);
    bindControls(container, movie, state, days);
  } catch (err) {
    container.innerHTML = layout(movie, state, days, null, false, err.message);
    bindControls(container, movie, state, days);
  }
}

function bindControls(container, movie, state, days) {
  container.querySelector("#city-filter")?.addEventListener("change", (e) => {
    uiState.setCity(e.target.value);
    renderShell(container, movie, { ...state, city: e.target.value }, days);
  });
  container.querySelectorAll("[data-date]").forEach((btn) => {
    btn.addEventListener("click", () => renderShell(container, movie, { ...state, date: btn.dataset.date }, days));
  });
  container.querySelectorAll("[data-book-show]").forEach((btn) => {
    btn.addEventListener("click", () => {
      bookingDraft.clear();
      navigate(`/shows/${btn.dataset.bookShow}/seats`);
    });
  });
}

function layout(movie, state, days, showsPage, loading, error) {
  const shows = showsPage?.content || [];
  const byTheatre = groupBy(shows, (s) => `${s.theatreName}||${s.city}`);

  return `
    <div class="page">
      <div class="panel row" style="gap:24px; align-items:flex-start; margin-bottom:28px; flex-wrap:wrap;">
        <div class="movie-poster" style="width:160px; flex-shrink:0; border-radius:14px;">
          ${movie.posterUrl ? `<img src="${escapeHtml(movie.posterUrl)}" alt="${escapeHtml(movie.title)}" />` : (movie.title[0] || "?").toUpperCase()}
          <span class="cert-badge">${escapeHtml(movie.certificate || "UA")}</span>
        </div>
        <div style="min-width:240px; flex:1;">
          <div class="eyebrow">${escapeHtml(movie.genre || "")} &middot; ${escapeHtml(movie.language || "")}</div>
          <h1>${escapeHtml(movie.title)}</h1>
          <p class="mono" style="color:var(--mist);">${movie.duration ? movie.duration + " min" : ""} ${movie.releaseDate ? " &middot; Released " + dateOnly(movie.releaseDate) : ""}</p>
          <p>${escapeHtml(movie.description || "No synopsis available yet.")}</p>
        </div>
      </div>

      <div class="row-between" style="margin-bottom:16px; flex-wrap:wrap; gap:16px;">
        <h2 style="margin:0;">Showtimes</h2>
        <div class="field" style="min-width:180px;">
          <label for="city-filter">City</label>
          <select id="city-filter">
            ${CITIES.map((c) => `<option value="${c}" ${c === state.city ? "selected" : ""}>${c}</option>`).join("")}
          </select>
        </div>
      </div>

      <div class="row" style="gap:8px; overflow-x:auto; padding-bottom:6px; margin-bottom:24px;">
        ${days
          .map(
            (d) => `<button class="btn ${d === state.date ? "btn-gold" : "btn-ghost"} btn-sm" data-date="${d}" style="flex-shrink:0;">${dateOnly(d)}</button>`
          )
          .join("")}
      </div>

      ${error ? `<div class="empty-state"><h3>Couldn't load showtimes</h3><p>${escapeHtml(error)}</p></div>` : ""}
      ${loading ? `<div class="skeleton" style="height:160px;"></div>` : ""}
      ${!loading && !error ? renderTheatres(byTheatre) : ""}
    </div>
  `;
}

function renderTheatres(byTheatre) {
  const entries = Object.entries(byTheatre);
  if (entries.length === 0) {
    return `<div class="empty-state"><h3>No shows scheduled</h3><p>Try another date or city — or check back once shows are added.</p></div>`;
  }
  return `
    <div class="stack">
      ${entries
        .map(([key, shows]) => {
          const [theatreName, city] = key.split("||");
          return `
            <div class="panel">
              <div class="row-between" style="margin-bottom:14px;">
                <h3 style="margin:0;">${escapeHtml(theatreName)}</h3>
                <span class="badge badge-neutral">${escapeHtml(city)}</span>
              </div>
              <div class="row" style="flex-wrap:wrap; gap:10px;">
                ${shows
                  .map(
                    (s) => `
                  <button class="btn btn-ghost btn-sm" data-book-show="${s.id}" style="flex-direction:column; align-items:flex-start; height:auto; padding:10px 14px;">
                    <span class="mono" style="font-weight:700;">${timeOnly(s.showTime)}</span>
                    <span style="font-size:.72rem; color:var(--mist);">from ${money(s.basePrice)}</span>
                  </button>
                `
                  )
                  .join("")}
              </div>
            </div>
          `;
        })
        .join("")}
    </div>
  `;
}

function groupBy(arr, keyFn) {
  return arr.reduce((acc, item) => {
    const key = keyFn(item);
    (acc[key] ||= []).push(item);
    return acc;
  }, {});
}
