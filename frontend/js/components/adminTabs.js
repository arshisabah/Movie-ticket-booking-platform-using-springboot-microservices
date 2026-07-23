export function adminTabsHtml(active) {
  return `
    <div class="tabs">
      <a href="#/admin/movies" class="tab ${active === "movies" ? "active" : ""}" style="text-decoration:none;">Movies</a>
      <a href="#/admin/venues" class="tab ${active === "venues" ? "active" : ""}" style="text-decoration:none;">Venues &amp; Shows</a>
    </div>
  `;
}

// Tabs are plain links (hash navigation) so there's nothing to wire — kept
// as a function for symmetry/future use (e.g. unsaved-changes guard).
export function bindAdminTabs() {}
