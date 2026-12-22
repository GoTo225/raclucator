# The web app behind a small web server that runs without root rights.
FROM nginxinc/nginx-unprivileged:stable-alpine-slim

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY index.html style.css sw.js manifest.webmanifest /usr/share/nginx/html/
COPY js /usr/share/nginx/html/js/
COPY fonts /usr/share/nginx/html/fonts/
COPY icons /usr/share/nginx/html/icons/
COPY screens /usr/share/nginx/html/screens/

EXPOSE 8080
HEALTHCHECK --interval=1m --timeout=3s CMD wget -q -O /dev/null http://127.0.0.1:8080/ || exit 1
