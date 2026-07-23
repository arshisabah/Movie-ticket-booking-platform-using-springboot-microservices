// Everything goes through the API Gateway — no service is ever called directly.
export const API_BASE = window.MARQUEE_API_BASE || "http://localhost:8080/api/v1";

export const CITIES = [
  "Bengaluru", "Mumbai", "Delhi NCR", "Hyderabad", "Chennai", "Pune", "Kolkata",
];

export const CERTIFICATES = ["U", "UA", "A", "S"];
export const SCREEN_TYPES = ["STANDARD", "PREMIUM", "IMAX", "RECLINER", "FOUR_DX"];
