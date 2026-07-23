import { api } from "../api.js";
import { navigate } from "../router.js";
import { auth } from "../store.js";
import { toast } from "../components/toast.js";

export async function renderLogin(container) {
  if (auth.isLoggedIn) {
    navigate("/");
    return;
  }
  paint(container, false);
}

function paint(container, submitting, error) {
  container.innerHTML = `
    <div class="page page-narrow">
      <div class="eyebrow">Welcome back</div>
      <h1>Sign in</h1>
      <div class="form-card">
        <form id="login-form" class="stack">
          <div class="field">
            <label for="email">Email</label>
            <input id="email" name="email" type="email" placeholder="you@example.com" required />
          </div>
          <div class="field">
            <label for="password">Password</label>
            <input id="password" name="password" type="password" placeholder="&bull;&bull;&bull;&bull;&bull;&bull;&bull;&bull;" required />
          </div>
          ${error ? `<div class="field-error">${error}</div>` : ""}
          <button class="btn btn-primary btn-block" type="submit" ${submitting ? "disabled" : ""}>${submitting ? "Signing in…" : "Sign in"}</button>
        </form>
        <p style="margin-top:18px; text-align:center;">New to Marquee? <a href="#/register" style="color:var(--bulb);">Create an account</a></p>
      </div>
    </div>
  `;

  container.querySelector("#login-form").addEventListener("submit", async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    paint(container, true);
    try {
      const user = await api.login({ email: fd.get("email").trim(), password: fd.get("password") });
      auth.login(user);
      toast(`Welcome back, ${user.name}`);
      navigate("/");
    } catch (err) {
      paint(container, false, err.message);
    }
  });
}
