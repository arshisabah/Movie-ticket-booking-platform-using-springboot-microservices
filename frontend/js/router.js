const routes = [];
let mountEl = null;
let notFoundHandler = (container) => {
  container.innerHTML = `<div class="page"><div class="empty-state"><h3>Page not found</h3><p>That screen doesn't exist. Head back to the lobby.</p><a class="btn btn-primary" href="#/">Back home</a></div></div>`;
};
let onNavigate = () => {};
let renderToken = 0;

export function registerRoute(pattern, handler, opts = {}) {
  const paramNames = [];
  const regexStr = pattern
    .split("/")
    .map((seg) => {
      if (seg.startsWith(":")) {
        paramNames.push(seg.slice(1));
        return "([^/]+)";
      }
      return seg.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
    })
    .join("/");
  routes.push({ regex: new RegExp(`^${regexStr}$`), paramNames, handler, opts });
}

export function setNotFound(handler) {
  notFoundHandler = handler;
}

export function onRouteChange(fn) {
  onNavigate = fn;
}

export function initRouter(el) {
  mountEl = el;
  window.addEventListener("hashchange", render);
  render();
}

export function navigate(path) {
  if (currentPath() === path) {
    render();
  } else {
    window.location.hash = path;
  }
}

function currentPath() {
  const hash = window.location.hash.replace(/^#/, "");
  return hash || "/";
}

async function render() {
  const myToken = ++renderToken;
  const full = currentPath();
  const [pathname, qs] = full.split("?");
  const query = Object.fromEntries(new URLSearchParams(qs || ""));

  onNavigate(pathname);
  window.scrollTo(0, 0);

  for (const route of routes) {
    const m = pathname.match(route.regex);
    if (m) {
      const params = {};
      route.paramNames.forEach((name, i) => (params[name] = decodeURIComponent(m[i + 1])));

      if (route.opts.requireAuth && !route.opts.isAllowed()) {
        navigate("/login");
        return;
      }

      mountEl.innerHTML = `<div class="page"><div class="skeleton" style="height:220px;border-radius:20px;"></div></div>`;
      try {
        await route.handler(mountEl, { params, query });
      } catch (err) {
        if (myToken !== renderToken) return;
        mountEl.innerHTML = `<div class="page"><div class="empty-state"><h3>Something went wrong</h3><p>${escapeHtml(
          err.message || String(err)
        )}</p></div></div>`;
      }
      return;
    }
  }
  notFoundHandler(mountEl);
}

export function escapeHtml(str = "") {
  return String(str)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}
