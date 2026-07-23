# Static SPA — hash-based routing means nginx never needs to know about
# app routes; it only ever serves index.html and the asset files.
FROM nginx:1.27-alpine

COPY . /usr/share/nginx/html

EXPOSE 80

HEALTHCHECK --interval=15s --timeout=3s --retries=5 \
  CMD wget -qO- http://localhost/ >/dev/null 2>&1 || exit 1
