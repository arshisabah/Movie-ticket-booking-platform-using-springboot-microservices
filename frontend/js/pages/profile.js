import { api } from "../api.js";
import { escapeHtml, navigate } from "../router.js";
import { auth } from "../store.js";
import { toast } from "../components/toast.js";
import { CITIES } from "../config.js";

export async function renderProfile(container) {
  if (!auth.isLoggedIn) {
    navigate("/login");
    return;
  }

  container.innerHTML = `<div class="page page-narrow"><div class="skeleton" style="height:280px;border-radius:20px;"></div></div>`;

  let user;
  try {
    user = await api.getUser(auth.current.id);
  } catch (err) {
    container.innerHTML = `<div class="page"><div class="empty-state"><h3>Couldn't load your profile</h3><p>${escapeHtml(err.message)}</p></div></div>`;
    return;
  }

  paint(container, user);
}

function paint(container, user, saving) {
  container.innerHTML = `
    <div class="page page-narrow">
      <div class="eyebrow">Account</div>
      <h1>Your profile</h1>

      <div class="form-card">
        <form id="profile-form" class="stack">
          <div class="field">
            <label for="email">Email</label>
            <input id="email" value="${escapeHtml(user.email)}" disabled />
          </div>
          <div class="form-grid">
            <div class="field">
              <label for="name">Name</label>
              <input id="name" name="name" value="${escapeHtml(user.name)}" required />
            </div>
            <div class="field">
              <label for="phone">Phone</label>
              <input id="phone" name="phone" value="${escapeHtml(user.phone)}" required />
            </div>
          </div>
          <div class="field">
            <label for="city">City</label>
            <select id="city" name="city">
              ${CITIES.map((c) => `<option value="${c}" ${c === user.city ? "selected" : ""}>${c}</option>`).join("")}
            </select>
          </div>
          <div id="form-error" class="field-error"></div>
          <button class="btn btn-primary" type="submit" ${saving ? "disabled" : ""}>${saving ? "Saving…" : "Save changes"}</button>
        </form>
      </div>
    </div>
  `;

  container.querySelector("#profile-form").addEventListener("submit", async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    const body = { name: fd.get("name").trim(), phone: fd.get("phone").trim(), city: fd.get("city") };
    paint(container, user, true);
    try {
      const updated = await api.updateUser(user.id, body);
      auth.updateProfile({ name: updated.name, city: updated.city });
      toast("Profile updated");
      paint(container, updated, false);
    } catch (err) {
      paint(container, user, false);
      container.querySelector("#form-error").textContent = err.message;
    }
  });
}
