import { registerRoute, initRouter } from "./router.js";
import { mountNavbar } from "./components/navbar.js";
import { auth } from "./store.js";
import { API_BASE } from "./config.js";

import { renderHome } from "./pages/home.js";
import { renderMovieDetails } from "./pages/movieDetails.js";
import { renderSeatSelect } from "./pages/seatSelect.js";
import { renderCheckout } from "./pages/checkout.js";
import { renderConfirmation } from "./pages/confirmation.js";
import { renderMyBookings } from "./pages/myBookings.js";
import { renderBookingDetails } from "./pages/bookingDetails.js";
import { renderProfile } from "./pages/profile.js";
import { renderLogin } from "./pages/login.js";
import { renderRegister } from "./pages/register.js";
import { renderAdminMovies } from "./pages/adminMovies.js";
import { renderAdminVenues } from "./pages/adminVenues.js";

document.getElementById("api-target").textContent = `API: ${API_BASE}`;

mountNavbar();

registerRoute("/", renderHome);
registerRoute("/login", renderLogin);
registerRoute("/register", renderRegister);
registerRoute("/movies/:id", renderMovieDetails);
registerRoute("/shows/:id/seats", renderSeatSelect);
registerRoute("/checkout", renderCheckout, { requireAuth: true, isAllowed: () => auth.isLoggedIn });
registerRoute("/confirmation/:bookingId", renderConfirmation);
registerRoute("/my-bookings", renderMyBookings, { requireAuth: true, isAllowed: () => auth.isLoggedIn });
registerRoute("/bookings/:id", renderBookingDetails);
registerRoute("/profile", renderProfile, { requireAuth: true, isAllowed: () => auth.isLoggedIn });
registerRoute("/admin/movies", renderAdminMovies);
registerRoute("/admin/venues", renderAdminVenues);

initRouter(document.getElementById("app"));
