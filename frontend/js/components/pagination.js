export function paginationHtml(page) {
  if (!page || page.totalPages <= 1) return "";
  const current = page.pageNumber;
  return `
    <div class="pagination" data-pagination>
      <button class="btn btn-ghost btn-sm" data-page="${current - 1}" ${current === 0 ? "disabled" : ""}>&larr; Prev</button>
      <span class="page-info">Page ${current + 1} of ${page.totalPages}</span>
      <button class="btn btn-ghost btn-sm" data-page="${current + 1}" ${page.last ? "disabled" : ""}>Next &rarr;</button>
    </div>
  `;
}

export function wirePagination(container, onPage) {
  container.querySelector("[data-pagination]")?.addEventListener("click", (e) => {
    const btn = e.target.closest("button[data-page]");
    if (!btn || btn.disabled) return;
    onPage(Number(btn.dataset.page));
  });
}
