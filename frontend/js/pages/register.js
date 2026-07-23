import { api } from "../api.js";
import { navigate } from "../router.js";
import { auth } from "../store.js";
import { toast } from "../components/toast.js";
import { CITIES } from "../config.js";

export async function renderRegister(container) {
  if (auth.isLoggedIn) {
    navigate("/");
    return;
  }
  paint(container, false);
}

function paint(container, submitting, error) {
  container.innerHTML = `
    <div class="page page-narrow">
      <div class="eyebrow">First visit</div>
      <h1>Create your account</h1>
      <div class="form-card">
        <form id="register-form" class="stack">
          <div class="field">
            <label for="name">Full name</label>
            <input id="name" name="name" placeholder="Jordan Rivera" required />
          </div>
          <div class="form-grid">
            <div class="field">
              <label for="email">Email</label>
              <input id="email" name="email" type="email" placeholder="you@example.com" required />
            </div>
            <div class="field">
              <label for="phone">Phone</label>
              <input id="phone" name="phone" placeholder="98765 43210" required />
            </div>
          </div>
          <div class="form-grid">
            <div class="field">
              <label for="password">Password</label>
              <input id="password" name="password" type="password" placeholder="At least 8 characters" required minlength="8" />
            </div>
            <div class="field">
              <label for="city">City</label>
              <select id="city" name="city">
                ${CITIES.map((c) => `<option value="${c}">${c}</option>`).join("")}
              </select>
            </div>
          </div>
          ${error ? `<div class="field-error">${error}</div>` : ""}
          <button class="btn btn-primary btn-block" type="submit" ${submitting ? "disabled" : ""}>${submitting ? "Creating account…" : "Create account"}</button>
        </form>
        <p style="margin-top:18px; text-align:center;">Already have an account? <a href="#/login" style="color:var(--bulb);">Sign in</a></p>
      </div>
    </div>
  `;

  container.querySelector("#register-form").addEventListener("submit", async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    const body = {
      name: fd.get("name").trim(),
      email: fd.get("email").trim(),
      phone: fd.get("phone").trim(),
      password: fd.get("password"),
      city: fd.get("city"),
    };
    paint(container, true);
    try {
      const user = await api.register(body);
      auth.login(user);
      toast(`Welcome to Marquee, ${user.name}`);
      navigate("/");
    } catch (err) {
      const detail = err.errors?.length ? `${err.message}: ${err.errors.join(", ")}` : err.message;
      paint(container, false, detail);
    }
  });
}
