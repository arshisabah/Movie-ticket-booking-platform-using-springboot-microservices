import { auth } from "../store.js";
import { navigate } from "../router.js";

const LINKS = [
  { path: "/", label: "Now Showing" },
  { path: "/my-bookings", label: "My Bookings", auth: true },
  { path: "/admin/movies", label: "Admin", adminGroup: true },
];

export function mountNavbar() {
  const el = document.getElementById("navbar");
  render(el);
  auth.onChange(() => render(el));
  window.addEventListener("hashchange", () => highlightActive(el));
}

function render(el) {
  const user = auth.current;
  el.innerHTML = `
    <div class="marquee-inner">
      <a href="#/" class="brand">
        <span class="brand-mark">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M6 8h12M6 12h12M6 16h8" stroke="#0e1116" stroke-width="2" stroke-linecap="round"/>
          </svg>
        </span>
        Marquee
      </a>
      <nav class="nav-links">
        <a class="nav-link" data-path="/" href="#/">Now Showing</a>
        ${user ? `<a class="nav-link" data-path="/my-bookings" href="#/my-bookings">My Bookings</a>` : ""}
        <a class="nav-link" data-path="/admin/movies" href="#/admin/movies">Admin</a>
      </nav>
      <span class="spacer"></span>
      ${
        user
          ? `<div class="nav-user">
               <a class="nav-link" data-path="/profile" href="#/profile"><strong>${escape(user.name)}</strong></a>
               <button class="btn btn-ghost btn-sm" id="nav-logout">Sign out</button>
             </div>`
          : `<div class="row">
               <a class="btn btn-ghost btn-sm" href="#/login">Sign in</a>
               <a class="btn btn-primary btn-sm" href="#/register">Sign up</a>
             </div>`
      }
    </div>
  `;
  el.querySelector("#nav-logout")?.addEventListener("click", () => {
    auth.logout();
    navigate("/");
  });
  highlightActive(el);
}

function highlightActive(el) {
  const current = (window.location.hash.replace(/^#/, "") || "/").split("?")[0];
  el.querySelectorAll(".nav-link").forEach((a) => {
    const path = a.dataset.path;
    const isAdmin = path === "/admin/movies" && current.startsWith("/admin");
    a.classList.toggle("active", current === path || isAdmin);
  });
}

function escape(s = "") {
  return String(s).replace(/</g, "&lt;");
}
