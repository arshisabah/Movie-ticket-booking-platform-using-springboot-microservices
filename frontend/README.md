# Marquee — Frontend

A 12-page vanilla-JS single-page app for the BookMyShow-style backend. No
build step, no framework, no bundler — plain ES modules loaded straight by
the browser, hash-routed (`#/movies/12`), talking only to the API Gateway.

## Pages

| # | Route | Page |
|---|---|---|
| 1 | `#/` | Now Showing — browse & search movies |
| 2 | `#/movies/:id` | Movie details — synopsis + showtimes by city/date |
| 3 | `#/shows/:id/seats` | Seat selection — live seat map |
| 4 | `#/checkout` | Checkout — review + simulated payment |
| 5 | `#/confirmation/:bookingId` | Booking confirmation ticket |
| 6 | `#/my-bookings` | My Bookings — list + status filter |
| 7 | `#/bookings/:id` | Single booking detail |
| 8 | `#/profile` | Profile view/edit |
| 9 | `#/login` | Sign in |
| 10 | `#/register` | Create account |
| 11 | `#/admin/movies` | Admin — Movies CRUD |
| 12 | `#/admin/venues` | Admin — Screens & Shows CRUD (tabbed) |

## Design

Cinema-ticket-stub visual language: a near-black theatre palette (`#0e1116`)
with a marquee-red primary accent and a bulb-gold secondary accent, `Anton`
for display type and `Inter`/`IBM Plex Mono` for body/data. The signature
element is the torn-edge ticket-stub card (dashed perforation, punched
notches) reused for movie bookings and the final confirmation ticket; the
seat map sits under a curved glowing "screen" arc, with seats colored
green/gold/red for available/held/booked.

## Running it

This is static HTML/CSS/JS — any static file server works. From this folder:

```bash
python3 -m http.server 5173
# then open http://localhost:5173
```

or with Docker:

```bash
docker build -t marquee-frontend .
docker run -p 5173:80 marquee-frontend
```

By default it calls the API Gateway at `http://localhost:8080/api/v1`
(see `js/config.js`). If your gateway runs elsewhere, either edit that
constant or set `window.MARQUEE_API_BASE` before `main.js` loads, e.g. add
to `index.html`:

```html
<script>window.MARQUEE_API_BASE = "https://your-gateway/api/v1";</script>
```

## Notes on the demo auth model

`user-service` has no JWT/session issuance — `login`/`register` simply
validate credentials and return the user record. The frontend treats that
response as a session and stores `{ id, name, email, city }` in
`localStorage` under `marquee.session`; every API call that needs a user
(bookings, profile) passes that `id` explicitly. There's no bearer token
because the backend skeleton doesn't issue one — this mirrors the API as
specced rather than inventing auth the services don't support.

## File layout

```
frontend/
  index.html
  css/styles.css
  js/
    config.js       API base URL + shared enums (cities, certificates, screen types)
    api.js          fetch wrapper around the ApiResponse envelope
    store.js         session (localStorage) + in-memory booking-flow draft
    router.js        hash router
    main.js           route table + bootstrap
    components/       navbar, toast, pagination, formatting, admin tabs
    pages/            one module per page (see table above)
```
