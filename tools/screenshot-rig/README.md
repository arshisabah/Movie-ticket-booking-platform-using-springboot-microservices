# Screenshot rig

Used to regenerate `docs/screenshots/*` and drive a real-browser smoke test
of the frontend without needing the full Java backend running.

`mock-server.js` serves the frontend's static files and a minimal mock of
every `/api/v1/*` endpoint the SPA calls, returning data shaped exactly
like the real `ApiResponse<T>` / `PageResponse<T>` envelopes. `screenshot.js`
drives the real UI with Playwright — login, browse, pick seats, pay, land
on a confirmed ticket — capturing a PNG at each step.

## Usage

```bash
node tools/screenshot-rig/mock-server.js   # serves the frontend + mock API on :5050
# in another terminal:
node tools/screenshot-rig/screenshot.js docs/screenshots
```

Requires `playwright` (`npm i -g playwright && npx playwright install chromium`)
and Node 18+. Only Node built-ins otherwise — no other dependencies.

## Swapping in the real backend

Once the Java services actually build and run in your environment, you can
skip the mock server entirely and point Playwright at the real stack instead:
edit `BASE` in `screenshot.js` to `http://localhost:5173` (the Docker
Compose frontend) and drop the `addInitScript` override of
`window.MARQUEE_API_BASE`, since the real frontend already defaults to
`http://localhost:8080/api/v1`.
